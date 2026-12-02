package br.com.rco.cockpit
import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Context
import kotlinx.coroutines.*
import java.util.UUID

data class Telemetry(val rpm:Int=0,val speed:Int=0,val coolant:Int=0,val intake:Int=0,val throttle:Int=0,val volts:Double=0.0,val lph:Double=0.0)

class Obd{
 private var sock:BluetoothSocket?=null
 val connected get()=sock?.isConnected==true
 @SuppressLint("MissingPermission")
 suspend fun connect(ctx:Context):Boolean=withContext(Dispatchers.IO){
  try{
   val ad=ctx.getSystemService(BluetoothManager::class.java).adapter
   val dev=ad.bondedDevices.firstOrNull{(it.name?:"").let{n->n.contains("OBD",true)||n.contains("ELM",true)}}?:return@withContext false
   val s=dev.createRfcommSocketToServiceRecord(UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"))
   s.connect();sock=s
   listOf("ATZ","ATE0","ATL0","ATSP0").forEach{cmd(it)};true
  }catch(e:Exception){false}}
 private fun cmd(c:String):String{
  val s=sock!!;s.outputStream.write((c+"\r").toByteArray());s.outputStream.flush()
  val sb=StringBuilder();val i=s.inputStream
  while(true){val ch=i.read();if(ch<0||ch=='>'.code)break;sb.append(ch.toChar())}
  return sb.toString()}
 private fun pid(p:String):List<Int>?{
  val r=cmd(p).replace("\\s".toRegex(),"").uppercase();val k=r.indexOf("41"+p.substring(2))
  if(k<0)return null
  return r.substring(k+4).chunked(2).mapNotNull{it.toIntOrNull(16)}}
 suspend fun read():Telemetry=withContext(Dispatchers.IO){
  fun List<Int>?.b(i:Int)=this?.getOrNull(i)
  val rpm=pid("010C").let{val a=it.b(0);val b=it.b(1);if(a!=null&&b!=null)(a*256+b)/4 else 0}
  val maf=pid("0110").let{val a=it.b(0);val b=it.b(1);if(a!=null&&b!=null)(a*256+b)/100.0 else 0.0}
  Telemetry(rpm,pid("010D").b(0)?:0,(pid("0105").b(0)?:40)-40,(pid("010F").b(0)?:40)-40,
   (pid("0111").b(0)?:0)*100/255,pid("0142").let{val a=it.b(0);val b=it.b(1);if(a!=null&&b!=null)(a*256+b)/1000.0 else 0.0},
   maf*3600/(14.7*740))} // L/h estimado pelo MAF (gasolina; ajuste para etanol)
}
