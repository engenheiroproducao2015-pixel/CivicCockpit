package br.com.rco.cockpit
val BRANDS=mapOf(
"Chevrolet" to listOf("Onix","Prisma","Tracker","S10","Cruze","Spin","Celta","Corsa","Montana"),
"Fiat" to listOf("Uno","Palio","Argo","Mobi","Cronos","Strada","Toro","Siena","Pulse"),
"Volkswagen" to listOf("Gol","Polo","Virtus","T-Cross","Nivus","Saveiro","Fox","Jetta","Amarok"),
"Ford" to listOf("Ka","Fiesta","Focus","EcoSport","Ranger","Fusion"),
"Honda" to listOf("Civic","Fit","City","HR-V","CR-V","WR-V","Accord"),
"Toyota" to listOf("Corolla","Etios","Yaris","Hilux","SW4","RAV4"),
"Hyundai" to listOf("HB20","HB20S","Creta","Tucson","ix35"),
"Renault" to listOf("Kwid","Sandero","Logan","Duster","Captur","Oroch"),
"Nissan" to listOf("March","Versa","Kicks","Frontier","Sentra"),
"Jeep" to listOf("Renegade","Compass","Commander"),
"Peugeot" to listOf("207","208","2008","308"),"Citroën" to listOf("C3","C4 Cactus","Aircross"),
"Mitsubishi" to listOf("L200","ASX","Pajero Sport","Eclipse Cross"),"Kia" to listOf("Picanto","Cerato","Sportage","Sorento"),
"BMW" to listOf("Série 3","X1","X3"),"Mercedes-Benz" to listOf("Classe C","GLA","Sprinter"),
"Audi" to listOf("A3","A4","Q3"),"Volvo" to listOf("XC40","XC60"),"BYD" to listOf("Dolphin","Song Plus","Seal"),"GWM" to listOf("Haval H6","Ora 03"))
// Frequências da Grande SP: confira e ajuste na tela Rádio FM
val DEFAULT_STATIONS=listOf("Jovem Pan" to 100.9,"CBN" to 90.5,"Band FM" to 96.1,"Mix FM" to 106.3,"Energia 97" to 97.7,"Nova Brasil" to 89.7,"Alpha FM" to 101.7,"Kiss FM" to 92.5,"Transamérica" to 100.1,"89 FM" to 89.1,"Antena 1" to 94.7)
val APPS=listOf("Maps" to "com.google.android.apps.maps","Waze" to "com.waze","Spotify" to "com.spotify.music","YouTube Music" to "com.google.android.apps.youtube.music","YouTube" to "com.google.android.youtube","Netflix" to "com.netflix.mediaclient","Android Auto" to "com.google.android.projection.gearhead")
/** Sintonizador FM: a API depende do fabricante da multimídia (V7.52BT). Implemente aqui o serviço/broadcast do rádio dela. */
object FmTuner{fun tune(mhz:Double):Boolean=false}
