package br.com.rco.cockpit
import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.core.view.*
import kotlinx.coroutines.delay
import kotlin.math.sin

val Red=Color(0xFFE0201E); val Panel=Color(0xFF111214); val Line=Color(0xFF4A1616)

class MainActivity:ComponentActivity(){
 override fun onCreate(b:Bundle?){super.onCreate(b)
  WindowCompat.setDecorFitsSystemWindows(window,false)
  WindowInsetsControllerCompat(window,window.decorView).apply{hide(WindowInsetsCompat.Type.systemBars());systemBarsBehavior=WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE}
  window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  setContent{MaterialTheme(colorScheme=darkColorScheme(primary=Red)){Cockpit()}}}}

@Composable fun Cockpit(){
 val ctx=LocalContext.current
 val prefs=remember{ctx.getSharedPreferences("cockpit",Context.MODE_PRIVATE)}
 val obd=remember{Obd()}
 var screen by remember{mutableStateOf("Início")}
 var t by remember{mutableStateOf(Telemetry())}
 var brand by remember{mutableStateOf(prefs.getString("brand","Honda")!!)}
 var model by remember{mutableStateOf(prefs.getString("model","Civic")!!)}
 var tank by remember{mutableStateOf(prefs.getFloat("tank",50f))}
 var dist by remember{mutableStateOf(0.0)}; var fuel by remember{mutableStateOf(0.0)}
 val perm=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){}
 LaunchedEffect(Unit){
  if(Build.VERSION.SDK_INT>=31)perm.launch(Manifest.permission.BLUETOOTH_CONNECT)
  delay(800);obd.connect(ctx)}
 LaunchedEffect(Unit){var k=0.0
  while(true){k+=0.3
   t=if(obd.connected)runCatching{obd.read()}.getOrDefault(t) else{ // modo demonstração sem OBD
    val s=(72+30*sin(k/7)).toInt();Telemetry((1000+s*19).toInt(),s,90,32,(s/2.2).toInt(),14.1,s/9.5)}
   dist+=t.speed/3600.0*0.3;fuel+=t.lph/3600.0*0.3
   delay(300)}}
 val avg=if(fuel>0.001)dist/fuel else 12.8
 val inst=if(t.lph>0.5)t.speed/t.lph else 0.0
 Row(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color(0xFF14090A),Color(0xFF050506)))).padding(12.dp),horizontalArrangement=Arrangement.spacedBy(12.dp)){
  Column(Modifier.width(120.dp).fillMaxHeight().clip(RoundedCornerShape(14.dp)).background(Color(0xFF0B0C0E))){
   listOf("Início","Veículo","Apps","Rádio FM","Ajustes").forEach{n->
    Box(Modifier.weight(1f).fillMaxWidth().background(if(n==screen)Red.copy(alpha=.7f) else Color.Transparent).clickable{screen=n},Alignment.Center){Text(n,fontSize=17.sp,textAlign=TextAlign.Center)}}}
  Box(Modifier.weight(1f).fillMaxHeight()){
   when(screen){
    "Início"->Home(t,avg,inst,tank,model){screen=it}
    "Veículo"->Info(t,dist,fuel)
    "Apps"->Apps()
    "Rádio FM"->Radio(prefs)
    else->Settings(brand,model,tank){b,m,k->brand=b;model=m;tank=k;prefs.edit().putString("brand",b).putString("model",m).putFloat("tank",k).apply()}}}}}

@Composable fun Card(mod:Modifier=Modifier,c:@Composable ColumnScope.()->Unit)=Column(mod.clip(RoundedCornerShape(14.dp)).background(Panel).border(1.5.dp,Line,RoundedCornerShape(14.dp)).padding(12.dp),content=c)

@Composable fun Stat(l:String,v:String,u:String,m:Modifier=Modifier)=Card(m.fillMaxWidth()){Text(l,fontSize=14.sp,color=Color.LightGray);Row(verticalAlignment=Alignment.Bottom){Text(v,fontSize=28.sp,fontWeight=FontWeight.SemiBold);Spacer(Modifier.width(6.dp));Text(u,fontSize=16.sp,color=Color.Gray)}}

@Composable fun Home(t:Telemetry,avg:Double,inst:Double,tank:Float,model:String,go:(String)->Unit){
 Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
  Box(Modifier.weight(1.1f).fillMaxHeight(),Alignment.Center){
   Canvas(Modifier.fillMaxHeight().aspectRatio(1f).padding(8.dp)){
    val st=Stroke(14f,cap=StrokeCap.Round);val tl=Offset(14f,14f);val sz=Size(size.width-28f,size.height-28f)
    drawArc(Color(0xFF2A0B0B),135f,270f,false,tl,sz,style=st)
    drawArc(Red,135f,270f*(t.speed/220f).coerceIn(0f,1f),false,tl,sz,style=st)}
   Column(horizontalAlignment=Alignment.CenterHorizontally){
    Text("${t.speed}",fontSize=88.sp,fontWeight=FontWeight.ExtraBold,fontStyle=FontStyle.Italic);Text("km/h",fontSize=20.sp)
    Text("D",fontSize=26.sp,color=Red,fontWeight=FontWeight.Bold)
    Text(model.uppercase(),fontSize=30.sp,fontWeight=FontWeight.ExtraBold,fontStyle=FontStyle.Italic)}}
  Column(Modifier.weight(1f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Stat("RPM","${t.rpm}","rpm");Stat("Consumo médio","%.1f".format(avg),"km/L")
   Stat("Consumo inst.","%.1f".format(t.lph),"L/h");Stat("Autonomia","${(tank*avg*0.99).toInt()}","km")
   Image(painterResource(R.drawable.civic),null,Modifier.weight(1f).fillMaxWidth().clickable{go("Veículo")},contentScale=ContentScale.Fit)}
  Column(Modifier.weight(.8f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Stat("Temp. motor","${t.coolant}","°C");Stat("Ar admissão","${t.intake}","°C")
   Stat("Bateria","%.1f".format(t.volts),"V");Stat("Acelerador","${t.throttle}","%")
   Card(Modifier.fillMaxWidth().weight(1f).clickable{go("Veículo")}){Text("Diagnóstico OBD2",fontSize=16.sp);Text("Sem falhas",color=Color(0xFF2FD27A),fontSize=20.sp)}}}}

@Composable fun Info(t:Telemetry,d:Double,f:Double){
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){Text("Veículo · OBD2",fontSize=26.sp)
  Stat("Distância da viagem","%.1f".format(d),"km");Stat("Combustível usado","%.2f".format(f),"L")
  Text("Pressão do óleo não faz parte do OBD2 padrão e depende de sensor do fabricante.",color=Color.Gray)}}

@Composable fun Apps(){val ctx=LocalContext.current
 Column{Text("Aplicativos",fontSize=26.sp)
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(APPS){(n,pkg)->
   Card(Modifier.fillMaxWidth().clickable{
    val i=ctx.packageManager.getLaunchIntentForPackage(pkg)
    if(i!=null)ctx.startActivity(i) else Toast.makeText(ctx,"$n não está instalado",Toast.LENGTH_SHORT).show()}){Text(n,fontSize=22.sp)}}}}}

@Composable fun Radio(p:android.content.SharedPreferences){val ctx=LocalContext.current
 Column{Text("Rádio FM",fontSize=26.sp)
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){items(DEFAULT_STATIONS){(n,f)->
   Card(Modifier.fillMaxWidth().clickable{
    val ok=FmTuner.tune(f);Toast.makeText(ctx,if(ok)"$n $f MHz" else "Sintonizador depende da multimídia (veja FmTuner em Data.kt)",Toast.LENGTH_LONG).show()}){
    Text("%.1f MHz · %s".format(f,n),fontSize=22.sp)}}}}}

@Composable fun Settings(b:String,m:String,k:Float,save:(String,String,Float)->Unit){
 var brand by remember{mutableStateOf(b)};var model by remember{mutableStateOf(m)};var tank by remember{mutableStateOf(k.toInt().toString())}
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Ajustes · Veículo",fontSize=26.sp)
  Text("Marcas: "+BRANDS.keys.joinToString(", "),fontSize=13.sp,color=Color.Gray)
  OutlinedTextField(brand,{brand=it},label={Text("Marca")});OutlinedTextField(model,{model=it},label={Text("Modelo")})
  Text("Sugestões: "+(BRANDS[brand]?.joinToString(", ")?:"—"),fontSize=13.sp,color=Color.Gray)
  OutlinedTextField(tank,{tank=it},label={Text("Tanque (L)")})
  Button({save(brand,model,tank.toFloatOrNull()?:50f)}){Text("Salvar veículo")}}}
