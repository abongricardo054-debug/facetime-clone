package com.example.facetime
import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.webkit.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlin.random.Random

data class Contact(val name:String,val number:String)
class MainActivity:ComponentActivity(){override fun onCreate(b:Bundle?){super.onCreate(b);setContent{App()}}}

fun loadContacts(c:Context):List<Contact>{
 if(ContextCompat.checkSelfPermission(c,Manifest.permission.READ_CONTACTS)!=PackageManager.PERMISSION_GRANTED)return emptyList()
 val out=linkedMapOf<String,Contact>()
 c.contentResolver.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER),null,null,ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME+" ASC")?.use{cur->
  while(cur.moveToNext()){val n=cur.getString(0)?:"";val p=cur.getString(1)?:"";if(n.isNotBlank())out.putIfAbsent(n.lowercase(),Contact(n,p))}}
 return out.values.toList()}
fun code()= (100000..999999).random().toString()
fun link(c:String)="https://meet.jit.si/FaceTime26-$c"

@Composable fun Glass(mod:Modifier=Modifier,content:@Composable BoxScope.()->Unit){
 Box(mod.clip(RoundedCornerShape(28.dp)).background(Color.White.copy(.55f)).border(1.dp,Color.White.copy(.8f),RoundedCornerShape(28.dp)).padding(16.dp),content=content)}

@Composable fun App(){
 val ctx=LocalContext.current;var tick by remember{mutableStateOf(0)};var audioOnly by remember{mutableStateOf(false)};var incoming by remember{mutableStateOf<List<String>?>(null)}
 var contacts by remember{mutableStateOf(loadContacts(ctx))}
 var search by remember{mutableStateOf("")}
 var room by remember{mutableStateOf<String?>(null)};var audio by remember{mutableStateOf(false)}
 var showNew by remember{mutableStateOf(false)}
 var linkCode by remember{mutableStateOf<String?>(null)}
 var pending by remember{mutableStateOf<Contact?>(null)}
 val perm=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){contacts=loadContacts(ctx)}
 LaunchedEffect(Unit){perm.launch(arrayOf(Manifest.permission.READ_CONTACTS,Manifest.permission.CAMERA,Manifest.permission.RECORD_AUDIO))};LaunchedEffect(Unit){while(true){val p=ctx.getSharedPreferences("call",0);val n=p.getString("in_name",null);if(n!=null)incoming=listOf(n,p.getString("in_room","")?:"",p.getString("in_audio","0")?:"0");kotlinx.coroutines.delay(2000)}}
 if(room!=null){Call(audio,room!!){room=null};return};if(incoming!=null){val inc=incoming!!;AlertDialog(onDismissRequest={},title={Text("Incoming call")},text={Text(inc[0]+" is calling")},confirmButton={TextButton(onClick={ctx.getSharedPreferences("call",0).edit().clear().apply();audioOnly=inc.getOrElse(2){"0"}=="1";room=inc[1];incoming=null}){Text("Accept")}},dismissButton={TextButton(onClick={ctx.getSharedPreferences("call",0).edit().clear().apply();incoming=null}){Text("Decline")}})}
 Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFBFE3FF),Color(0xFFE8D7FF),Color(0xFFFFD6E8))))){
  Column(Modifier.fillMaxSize().padding(20.dp)){
   Spacer(Modifier.height(28.dp))
   Text("FaceTime",fontSize=40.sp,fontWeight=FontWeight.Bold,color=Color.Black)
   Text("iOS 26 Liquid Glass",color=Color.DarkGray)
      Spacer(Modifier.height(12.dp))
   Glass(Modifier.fillMaxWidth()){Column{
    Text(nowText(),fontWeight=FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    Text("Last call",color=Color.DarkGray,fontSize=13.sp)
    Text(lastText(ctx),fontWeight=FontWeight.Bold)
   }}
   Spacer(Modifier.height(18.dp))
   OutlinedTextField(search,{search=it},Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White.copy(.6f)),placeholder={Text("Search contacts")},singleLine=true,shape=RoundedCornerShape(24.dp))
   Spacer(Modifier.height(16.dp))
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
    Button({showNew=true},Modifier.weight(1f).height(54.dp),shape=RoundedCornerShape(27.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF34C759))){Text("＋ New FaceTime",color=Color.White,maxLines=1)}
    Button({linkCode=code()},Modifier.weight(1f).height(54.dp),shape=RoundedCornerShape(27.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White.copy(.75f))){Text("🔗 Create Link",color=Color.Black,maxLines=1)}
   }
   Spacer(Modifier.height(18.dp))
   if(contacts.isEmpty()){
    Glass(Modifier.fillMaxWidth()){Column{
     Text("No contacts shown",fontWeight=FontWeight.Bold,fontSize=18.sp)
     Text("Allow Contactspermission, or your phone has no saved contacts.")
     Spacer(Modifier.height(10.dp))
     Button({perm.launch(arrayOf(Manifest.permission.READ_CONTACTS))}){Text("Allow Contacts")}
    }}
   }
   LazyColumn(verticalArrangement=Arrangement.spacedBy(12.dp)){
    items(contacts.filter{it.name.contains(search,true)}){ct->
     Glass(Modifier.fillMaxWidth()){Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
      Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFF8E8E93)),contentAlignment=Alignment.Center){Text(ct.name.take(1).uppercase(),color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
      Spacer(Modifier.width(12.dp))
      Column(Modifier.weight(1f)){Text(ct.name,fontWeight=FontWeight.SemiBold,fontSize=17.sp,maxLines=1);Text(ct.number,color=Color.DarkGray,maxLines=1)}
      IconButton({pending=ct;linkCode=code()}){Text("📹",fontSize=24.sp)}
     }}
    }
   }
  }
          }
  if(showNew){
  var input by remember{mutableStateOf("")}
  AlertDialog(onDismissRequest={showNew=false},title={Text("New FaceTime")},text={Column{
   Text("Enter the 6-digit code from a link, or paste the full link.")
   Spacer(Modifier.height(10.dp))
   OutlinedTextField(input,{input=it},placeholder={Text("Example 123456")},singleLine=true)
  }},confirmButton={Button(onClick={
   val clean=input.filter{it.isDigit()}.takeLast(6)
   if(clean.length==6){showNew=false;room=clean}else Toast.makeText(ctx,"Enter a valid 6-digit code",Toast.LENGTH_SHORT).show()
   if(clean.length==6)saveLast(ctx,"Joined call",clean)
  }){Text("Join Call")}},dismissButton={TextButton({showNew=false}){Text("Cancel")}})
 }
 if(linkCode!=null){
  val c=linkCode!!;val url=link(c)
  AlertDialog(onDismissRequest={linkCode=null;pending=null},title={Text(if(pending!=null)"Call ${pending!!.name}" else "FaceTime Link")},text={Column{
   Text("Share this link. When they open it, tap Join Call here and you will see/hear each other for real.")
   Spacer(Modifier.height(10.dp));Text("Code: $c",fontWeight=FontWeight.Bold,fontSize=20.sp);Text(url)
  }},confirmButton={Column{
   Button(onClick={saveLast(ctx,pending?.name?:"FaceTime Link",c);linkCode=null;pending=null;room=c},Modifier.fillMaxWidth()){Text("Join Call Now")}
   Button(onClick={
    val i=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,"Join my FaceTime call: $url Code: $c")}
    ctx.startActivity(Intent.createChooser(i,"Share FaceTime link"))
   },Modifier.fillMaxWidth()){Text("Share Link")}
   TextButton(onClick={
    val cm=ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("FaceTime",url));Toast.makeText(ctx,"Link copied",Toast.LENGTH_SHORT).show()
   },Modifier.fillMaxWidth()){Text("Copy Link")}
  }},dismissButton={TextButton({linkCode=null;pending=null}){Text("Close")}})
 }
}
@Composable fun Call(audio:Boolean=false, room:String,onLeave:()->Unit){
     val ctx=LocalContext.current
 var retry by remember{mutableStateOf(0)}
 val online=remember(retry){
  val cm=ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
  val net=cm.activeNetwork
  val caps=if(net==null)null else cm.getNetworkCapabilities(net)
  caps!=null&&(caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)||caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR)||caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET))
 }
 if(!online){
  Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFFBFE3FF),Color(0xFFFFD6E8)))),contentAlignment=Alignment.Center){
   Glass(Modifier.padding(24.dp)){Column(horizontalAlignment=Alignment.CenterHorizontally){
    Text("📡",fontSize=44.sp)
    Text("No Internet",fontSize=26.sp,fontWeight=FontWeight.Bold)
    Text("Turn on Wi-Fi or mobile data. Calls cannot work offline.")
    Spacer(Modifier.height(14.dp))
    Button({retry++},Modifier.fillMaxWidth()){Text("Retry")}
    TextButton(onLeave){Text("Leave")}
   }}
  }
  return
 }
 Box(Modifier.fillMaxSize().background(Color.Black)){
  AndroidView(factory={c->
   WebView(c).apply{
    settings.javaScriptEnabled=true
    settings.domStorageEnabled=true
    settings.mediaPlaybackRequiresUserGesture=false
    settings.userAgentString="Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36"
    webViewClient=WebViewClient()
    webChromeClient=object:WebChromeClient(){
     override fun onPermissionRequest(r:PermissionRequest){r.grant(r.resources)}
    }
    loadUrl(link(room)+"#config.prejoinPageEnabled=false&config.disableDeepLinking=true&config.startWithVideoMuted=$audio")
    }
  },Modifier.fillMaxSize())
  Button(onLeave,Modifier.align(Alignment.TopStart).padding(16.dp),shape=RoundedCornerShape(24.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.Red)){Text("Leave",color=Color.White)}
  Glass(Modifier.align(Alignment.TopEnd).padding(16.dp)){Text("Code $room",fontWeight=FontWeight.Bold)}
 }
}
fun saveLast(c:Context,who:String,code:String){
 val f=java.text.SimpleDateFormat("EEE, d MMM yyyy, h:mm a",java.util.Locale.getDefault())
 c.getSharedPreferences("ft",Context.MODE_PRIVATE).edit()
  .putString("who",who).putString("code",code)
  .putString("when",f.format(java.util.Date())).apply()
   val p=c.getSharedPreferences("ft",Context.MODE_PRIVATE)
 val old=p.getString("recents","")?:""
 val entry=who+"|"+code+"|"+f.format(java.util.Date())
 p.edit().putString("recents",(entry+"\n"+old).lines().filter{it.isNotBlank()}.take(30).joinToString("\n")).apply()
}
fun lastText(c:Context):String{
 val p=c.getSharedPreferences("ft",Context.MODE_PRIVATE)
 val who=p.getString("who",null)?:return "No calls yet"
 return "$who\n${p.getString("when","")}  •  Code ${p.getString("code","")}"
}
fun nowText():String{
 val h=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
 val greet=when{ h<12->"Good morning"; h<17->"Good afternoon"; else->"Good evening" }
 val f=java.text.SimpleDateFormat("EEE, d MMM yyyy, h:mm a",java.util.Locale.getDefault())
 return "$greet\n${f.format(java.util.Date())}"
}
fun recentsList(c:Context):List<List<String>>{
 val s=c.getSharedPreferences("ft",Context.MODE_PRIVATE).getString("recents","")?:""
 return s.lines().filter{it.isNotBlank()}.map{it.split("|")}
}
fun favs(c:Context):Set<String>{
 return c.getSharedPreferences("ft",Context.MODE_PRIVATE).getStringSet("favs",emptySet())?:emptySet()
}
fun toggleFav(c:Context,name:String){
 val p=c.getSharedPreferences("ft",Context.MODE_PRIVATE)
 val s=favs(c).toMutableSet()
 if(s.contains(name))s.remove(name) else s.add(name)
 p.edit().putStringSet("favs",s).apply()
}
fun clearRecents(c:Context){
 c.getSharedPreferences("ft",Context.MODE_PRIVATE).edit().remove("recents").ap cur current
}
