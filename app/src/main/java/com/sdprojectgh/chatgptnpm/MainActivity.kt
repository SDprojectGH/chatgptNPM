package com.sdprojectgh.chatgptnpm
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.util.zip.ZipInputStream
import com.flyfishxu.kadb.Kadb
import com.flyfishxu.kadb.cert.KadbCert
import com.flyfishxu.kadb.cert.OkioFilePrivateKeyStore
import okio.Path.Companion.toPath
import kotlinx.coroutines.runBlocking

class MainActivity : Activity() {
 private val zipPicker=10
 private val folderPicker=11
 private val apkPicker=12
 private var apkUri:Uri?=null
 private var zipUri:Uri?=null
 private var outputUri:Uri?=null
 private val adbClients=mutableMapOf<String,Kadb>()
 private val adbPrefs by lazy { getSharedPreferences("adb_devices",MODE_PRIVATE) }
 private lateinit var savedDevices:LinearLayout
 private lateinit var adbHostInput:EditText
 private lateinit var adbConnectPortInput:EditText
 private lateinit var adbDeviceNameInput:EditText
 private lateinit var adbStatusView:TextView
 private lateinit var status:TextView
 private lateinit var log:TextView
 private lateinit var progress:ProgressBar
 private val handler=Handler(Looper.getMainLooper())
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState); setContentView(R.layout.activity_main)
  status=findViewById(R.id.status); log=findViewById(R.id.log); progress=findViewById(R.id.progress)
  log.setTextIsSelectable(true)
  KadbCert.configure(OkioFilePrivateKeyStore(File(filesDir,"adb/adbkey.pem").absolutePath.toPath()))
  findViewById<Button>(R.id.copyLog).setOnClickListener { copyText(log.text.toString(),"Build log") }
  findViewById<Button>(R.id.help).setOnClickListener { showHelp() }
  findViewById<Button>(R.id.chooseZip).setOnClickListener { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/zip").addCategory(Intent.CATEGORY_OPENABLE),zipPicker) }
  findViewById<Button>(R.id.chooseOutput).setOnClickListener { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),folderPicker) }
  findViewById<Button>(R.id.build).setOnClickListener { startBuild() }
  findViewById<Button>(R.id.tabBuilder).setOnClickListener { showTab(false) }
  findViewById<Button>(R.id.tabAdb).setOnClickListener { showTab(true) }
  findViewById<Button>(R.id.chooseApk).setOnClickListener {
   startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/vnd.android.package-archive").addCategory(Intent.CATEGORY_OPENABLE),apkPicker)
  }
  findViewById<Button>(R.id.adbPair).setOnClickListener { startAdbPair() }
  findViewById<Button>(R.id.adbConnect).setOnClickListener { connectDirectDevice() }
  findViewById<Button>(R.id.adbInstall).setOnClickListener { startAdbInstall() }
  savedDevices=findViewById(R.id.savedAdbDevices)
  adbHostInput=findViewById(R.id.adbHost)
  adbConnectPortInput=findViewById(R.id.adbConnectPort)
  adbDeviceNameInput=findViewById(R.id.adbDeviceName)
  adbStatusView=findViewById(R.id.adbStatus)
  adbConnectPortInput.setText("5555")
  renderSavedDevices()
  reconnectSavedDevices()
 }
 private fun reconnectSavedDevices() {
  savedDeviceRows().forEach { row ->
   val p=row.split("|")
   if(p.size<3) return@forEach
   val name=p[0]; val host=p[1]; val port=p[2]; val key=deviceKey(host,port)
   Thread {
    try {
     val client=Kadb.create(host,port.toInt(),connectTimeout=7000,socketTimeout=10000)
     val response=client.shell("echo NPM_ADB_CONNECTED")
     if(response.exitCode==0) {
      synchronized(adbClients) { adbClients[key]?.close(); adbClients[key]=client }
      runOnUiThread { renderSavedDevices(); findViewById<TextView>(R.id.adbStatus).text="اتصال خودکار به $name برقرار شد." }
     } else client.close()
    } catch(_:Exception) { runOnUiThread { renderSavedDevices() } }
   }.start()
  }
 }
 override fun onResume() { super.onResume(); if(!Environment.isExternalStorageManager()) status.text="برای تبادل فایل با Termux، دسترسی مدیریت همه فایل‌ها را از تنظیمات فعال کنید." }
 @Deprecated("Legacy picker callback")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
  super.onActivityResult(requestCode,resultCode,data)
  if(resultCode!=RESULT_OK || data?.data==null) return
  if(requestCode==apkPicker) { apkUri=data.data; findViewById<TextView>(R.id.apkName).text=apkUri.toString() }
  else if(requestCode==zipPicker) { zipUri=data.data; findViewById<TextView>(R.id.zipName).text=zipUri.toString() }
  else if(requestCode==folderPicker) {
   outputUri=data.data
   contentResolver.takePersistableUriPermission(outputUri!!,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
   findViewById<TextView>(R.id.outputName).text="پوشه خروجی انتخاب شد"
  }
 }
 private fun showTab(adb:Boolean) {
  findViewById<View>(R.id.builderPanel).visibility=if(adb) View.GONE else View.VISIBLE
  findViewById<View>(R.id.adbPanel).visibility=if(adb) View.VISIBLE else View.GONE
  findViewById<Button>(R.id.tabBuilder).setBackgroundResource(if(adb) R.drawable.bg_button_secondary else R.drawable.bg_button_primary)
  findViewById<Button>(R.id.tabAdb).setBackgroundResource(if(adb) R.drawable.bg_button_primary else R.drawable.bg_button_secondary)
 }
 private fun adbReady():Boolean {
  return true
 }
 private fun startAdbPair() {
  if(!adbReady()) return
  val host=findViewById<EditText>(R.id.adbHost).text.toString().trim()
  val port=findViewById<EditText>(R.id.adbPairPort).text.toString().trim()
  val code=findViewById<EditText>(R.id.adbPairCode).text.toString().trim()
  if(host.isBlank() || port.isBlank() || code.length<6) { toast("IP، پورت Pairing و کد شش‌رقمی را وارد کنید."); return }
  runNativeAdbTask("pair") { runBlocking { Kadb.pair(host,port.toInt(),code) }; "جفت‌سازی موفق بود. پورت اتصال را وارد کنید." }
 }
 private fun deviceKey(host:String,port:String)="$host:$port"
 private fun savedDeviceRows():Set<String> = adbPrefs.getStringSet("devices", emptySet())?.toSet() ?: emptySet()
 private fun saveDevice(name:String,host:String,port:String) {
  val rows=savedDeviceRows().toMutableSet()
  rows.removeAll { it.split("|").let { p -> p.size>=3 && p[1]==host && p[2]==port } }
  rows.add("$name|$host|$port")
  adbPrefs.edit().putStringSet("devices",rows).apply()
 }
 private fun connectDirectDevice() {
  // Be tolerant of both field orders because some installed layouts show port first.
  val first=adbHostInput.text.toString().trim().removePrefix("http://").removePrefix("https://").trim().trimEnd('/')
  val second=adbConnectPortInput.text.toString().trim()
  val firstAsPort=first.toIntOrNull()
  val secondLooksLikeIp=second.matches(Regex("[0-9]{1,3}(\\.[0-9]{1,3}){3}"))
  val swapped=firstAsPort!=null && firstAsPort in 1..65535 && secondLooksLikeIp
  val enteredHost=if(swapped) second else first
  val enteredPort=if(swapped) first else second
  val normalizedHost=enteredHost
  val explicitPort=if(normalizedHost.count { it==':' }==1) normalizedHost.substringAfter(':').toIntOrNull() else null
  val host=if(explicitPort!=null) normalizedHost.substringBefore(':').trim() else normalizedHost
  val portNumber=when {
   explicitPort!=null -> explicitPort
   enteredPort.isBlank() -> 5555
   else -> enteredPort.toIntOrNull()
  }
  val name=adbDeviceNameInput.text.toString().trim().ifBlank { host }
  val validHost=host.matches(Regex("[A-Za-z0-9.-]+")) && host.any { it=='.' }
  if(!validHost) {
   toast("IP دستگاه را وارد کنید؛ مثلاً 192.168.100.19")
   adbHostInput.requestFocus()
   return
  }
  if(portNumber==null || portNumber !in 1..65535) {
   toast("پورت اتصال معتبر نیست. مقدار معمول تلویزیون 5555 است.")
   adbConnectPortInput.requestFocus()
   return
  }
  val port=portNumber.toString()
  // Normalize visible fields to the canonical order: IP first, port second.
  adbHostInput.setText(host)
  adbConnectPortInput.setText(port)
  val key=deviceKey(host,port)
  runNativeAdbTask("connect") {
   synchronized(adbClients) { adbClients.remove(key)?.close() }
   val client=Kadb.create(host,portNumber,connectTimeout=12000,socketTimeout=20000)
   try {
    val probe=client.shell("echo NPM_ADB_CONNECTED")
    if(probe.exitCode!=0) throw Exception(probe.output.ifBlank { "پاسخ معتبر از دستگاه دریافت نشد." })
    synchronized(adbClients) { adbClients[key]=client }
    saveDevice(name,host,port)
    runOnUiThread { renderSavedDevices() }
    "اتصال مستقیم به $name ($host:$port) برقرار شد و ذخیره شد؛ بدون Pair."
   } catch(e:Exception) { client.close(); throw e }
  }
 }
 private fun renderSavedDevices() {
  if(!::savedDevices.isInitialized) return
  savedDevices.removeAllViews()
  val rows=savedDeviceRows().sorted()
  if(rows.isEmpty()) {
   savedDevices.addView(TextView(this).apply { text="هنوز دستگاهی ذخیره نشده است."; setTextColor(0xFF64748B.toInt()); textSize=13f; setPadding(8,12,8,12) })
   return
  }
  rows.forEach { row ->
   val p=row.split("|")
   if(p.size<3) return@forEach
   val name=p[0]; val host=p[1]; val port=p[2]; val key=deviceKey(host,port)
   val line=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=android.view.Gravity.CENTER_VERTICAL; setPadding(8,8,8,8) }
   val info=TextView(this).apply { text="$name\\n$host:$port"; textSize=13f; setTextColor(0xFF1E293B.toInt()); layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f) }
   val connected=synchronized(adbClients) { adbClients.containsKey(key) }
   val connect=Button(this).apply { text=if(connected) "انتخاب" else "اتصال"; setOnClickListener {
    try {
     adbHostInput.setText(host)
     adbConnectPortInput.setText(port)
     adbDeviceNameInput.setText(name)
     adbStatusView.text="$name انتخاب شد. برای نصب APK، فایل را انتخاب و دکمه نصب را بزنید."
    } catch(e:Throwable) {
     android.util.Log.e("NPM-ADB","Select saved device failed",e)
     toast("انتخاب دستگاه ناموفق بود: ${e.message ?: e.javaClass.simpleName}")
    }
   } }
   val disconnect=Button(this).apply { text="قطع"; setOnClickListener {
    try {
     val client=synchronized(adbClients) { adbClients.remove(key) }
     try { client?.close() } catch(e:Throwable) { android.util.Log.w("NPM-ADB","Close client warning",e) }
     renderSavedDevices()
     this@MainActivity.findViewById<TextView>(R.id.adbStatus)?.text="اتصال $name قطع شد."
    } catch(e:Throwable) {
     android.util.Log.e("NPM-ADB","Disconnect failed",e)
     toast("قطع اتصال ناموفق بود: ${e.message ?: e.javaClass.simpleName}")
    }
   } }
   line.addView(info); line.addView(connect); line.addView(disconnect)
   savedDevices.addView(line)
   savedDevices.addView(View(this).apply { setBackgroundColor(0xFFE2E8F0.toInt()); layoutParams=LinearLayout.LayoutParams(-1,1) })
  }
 }
 private fun startAdbInstall() {
  if(!adbReady()) return
  val uri=apkUri
  val host=findViewById<EditText>(R.id.adbHost).text.toString().trim()
  val port=findViewById<EditText>(R.id.adbConnectPort).text.toString().trim()
  if(uri==null) { toast("ابتدا فایل APK را انتخاب کنید."); return }
  if(host.isBlank() || port.isBlank()) { toast("ابتدا یک دستگاه را از فهرست انتخاب یا متصل کنید."); return }
  try {
   val apk=File(cacheDir,"selected-install.apk")
   contentResolver.openInputStream(uri)?.use { input -> apk.outputStream().use { input.copyTo(it) } } ?: throw Exception("خواندن APK ممکن نشد.")
   runNativeAdbTask("install") {
    val key=deviceKey(host,port)
    val client=synchronized(adbClients) { adbClients[key] } ?: Kadb.create(host,port.toInt(),connectTimeout=15000,socketTimeout=120000).also { created -> synchronized(adbClients) { adbClients[key]=created } }
    client.install(apk,"-r")
    saveDevice(host,host,port)
    "نصب APK با موفقیت روی $host انجام شد."
   }
  } catch(e:Exception) { findViewById<TextView>(R.id.adbStatus).text="خطا: ${e.message}" }
 }
 private fun shellQuote(value:String)="'" + value.replace("'","'\\''") + "'"
 private fun runNativeAdbTask(label:String, operation:() -> String) {
  val bar=findViewById<ProgressBar>(R.id.adbProgress)
  val state=findViewById<TextView>(R.id.adbStatus)
  val output=findViewById<TextView>(R.id.adbLog)
  bar.visibility=View.VISIBLE
  state.text=when(label) { "pair" -> "در حال جفت‌سازی داخلی ADB..."; "connect" -> "در حال اتصال مستقیم ADB..."; else -> "در حال نصب APK..." }
  output.text="ارتباط مستقیم ADB؛ بدون Termux"
  Thread {
   try { val result=operation(); runOnUiThread { bar.visibility=View.GONE; state.text=result; output.append("\n$result") } }
   catch(e:Exception) { runOnUiThread { bar.visibility=View.GONE; state.text="عملیات ناموفق بود."; output.append("\nخطا: ${e.message ?: e.javaClass.simpleName}") } }
  }.start()
 }
 private fun startBuild() {
  val source=zipUri; val target=outputUri
  if(source==null || target==null) { toast("ابتدا ZIP و پوشه خروجی را انتخاب کنید."); return }
  if(!Environment.isExternalStorageManager()) {
   try { startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:$packageName"))) }
   catch(_:Exception) { startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
   return
  }
  if(packageManager.getLaunchIntentForPackage("com.termux")==null) { toast("ابتدا Termux را نصب کنید."); return }
  if(checkSelfPermission("com.termux.permission.RUN_COMMAND")!=PackageManager.PERMISSION_GRANTED) {
   status.text="مجوز اجرای فرمان در Termux داده نشده است. مجوز را با راهنمای داخل برنامه فعال کنید."
   toast("مجوز RUN_COMMAND لازم است؛ راهنمای برنامه را ببینید.")
   return
  }
  progress.visibility=View.VISIBLE; status.text="در حال آماده‌سازی پروژه..."
  Thread {
   try {
    val shared=File("/storage/emulated/0/Download/NpmBuilder"); val project=File(shared,"project")
    shared.mkdirs()
    if(project.exists()) { project.setWritable(true,true); project.deleteRecursively() }
    project.mkdirs(); unzipSafely(source,project)
    val root=if(File(project,"package.json").exists()) project else project.listFiles()?.firstOrNull { it.isDirectory && File(it,"package.json").exists() }
    if(root==null) throw Exception("package.json در ریشه ZIP یا یک پوشه سطح اول پیدا نشد.")
    if(root!=project) {
     val temp=File(shared,"project-temp"); temp.deleteRecursively(); root.copyRecursively(temp,true)
     project.deleteRecursively()
     if(!temp.renameTo(project)) throw Exception("انتقال پوشه پروژه ناموفق بود.")
    }
    File(shared,"status.txt").writeText("WAITING"); File(shared,"build.log").writeText(""); File(shared,"build.sh").writeText(BuilderScript.SCRIPT)
    val scriptPath="/storage/emulated/0/Download/NpmBuilder/build.sh"
    val statusPath="/storage/emulated/0/Download/NpmBuilder/status.txt"
    val command="echo RUNNING > '$statusPath'; exec /data/data/com.termux/files/usr/bin/bash '$scriptPath'"
    val intent=Intent("com.termux.RUN_COMMAND").apply {
     setClassName("com.termux","com.termux.app.RunCommandService")
     putExtra("com.termux.RUN_COMMAND_PATH","/data/data/com.termux/files/usr/bin/bash")
     putExtra("com.termux.RUN_COMMAND_ARGUMENTS",arrayOf("-lc",command))
     putExtra("com.termux.RUN_COMMAND_WORKDIR","/data/data/com.termux/files/home")
     putExtra("com.termux.RUN_COMMAND_BACKGROUND",false)
    }
    runOnUiThread { status.text="در حال اجرای Build در Termux..." }
    startService(intent)
    poll(target)
   } catch(e:Exception) { runOnUiThread { progress.visibility=View.GONE; status.text="خطا: ${e.message}" } }
  }.start()
 }
 private fun poll(target:Uri,startedAt:Long=System.currentTimeMillis()) {
  val shared=File("/storage/emulated/0/Download/NpmBuilder")
  val task=object:Runnable {
   override fun run() {
    try {
     val state=File(shared,"status.txt").takeIf { it.exists() }?.readText()?.trim() ?: "WAITING"
     File(shared,"build.log").takeIf { it.exists() }?.let { log.text=it.readText().takeLast(50000) }
     when(state) {
      "SUCCESS" -> { copyTreeToDocument(File(shared,"project/dist"),target,"dist"); progress.visibility=View.GONE; status.text="ساخت موفق بود؛ پوشه dist کپی شد." }
      "FAILED" -> { progress.visibility=View.GONE; status.text="ساخت ناموفق بود؛ لاگ را انتخاب و کپی کنید." }
      "WAITING" -> { if(System.currentTimeMillis()-startedAt>15000L) { progress.visibility=View.GONE; status.text="Termux فرمان را اجرا نکرد. مجوز RUN_COMMAND و allow-external-apps=true را بررسی کنید."; log.text="وضعیت WAITING است؛ فرمان به اسکریپت نرسیده. راهنمای داخل برنامه را ببینید." } else handler.postDelayed(this,2000) }
      else -> handler.postDelayed(this,2000)
     }
    } catch(e:Exception) { progress.visibility=View.GONE; status.text="خطا در دریافت خروجی: ${e.message}" }
   }
  }
  handler.post(task)
 }
 private fun unzipSafely(uri:Uri,dest:File) {
  contentResolver.openInputStream(uri)?.use { input -> ZipInputStream(input).use { zip ->
   var entry=zip.nextEntry; var total=0L
   while(entry!=null) {
    val out=File(dest,entry.name).canonicalFile
    if(!out.toPath().startsWith(dest.canonicalFile.toPath())) throw SecurityException("مسیر نامعتبر در ZIP")
    if(entry.isDirectory) out.mkdirs() else {
     out.parentFile?.mkdirs()
     out.outputStream().use { stream ->
      val buffer=ByteArray(8192); var count:Int
      while(zip.read(buffer).also { count=it }!=-1) { total+=count; if(total>1_500_000_000L) throw Exception("حجم استخراج ZIP بیش از حد مجاز است."); stream.write(buffer,0,count) }
     }
    }
    zip.closeEntry(); entry=zip.nextEntry
   }
  } } ?: throw Exception("خواندن فایل ZIP ممکن نشد.")
 }
 private fun copyTreeToDocument(source:File,parent:Uri,name:String) {
  val parentDocument=if(DocumentsContract.isTreeUri(parent)) DocumentsContract.buildDocumentUriUsingTree(parent,DocumentsContract.getTreeDocumentId(parent)) else parent
  val dir=DocumentsContract.createDocument(contentResolver,parentDocument,DocumentsContract.Document.MIME_TYPE_DIR,name) ?: throw Exception("ساخت پوشه خروجی ناموفق بود.")
  source.listFiles()?.forEach { file ->
   if(file.isDirectory) copyTreeToDocument(file,dir,file.name)
   else {
    val target=DocumentsContract.createDocument(contentResolver,dir,"application/octet-stream",file.name) ?: throw Exception("ساخت فایل ${file.name} ناموفق بود.")
    contentResolver.openOutputStream(target)?.use { out -> file.inputStream().use { it.copyTo(out) } }
   }
  }
 }
 private fun setupCopyButton(buttonId:Int, value:String) {
  findViewById<Button>(buttonId).setOnClickListener { copyText(value,"Termux command") }
 }
 private fun copyText(value:String,label:String) {
  val clipboard=getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
  clipboard.setPrimaryClip(ClipData.newPlainText(label,value))
  toast("متن کپی شد.")
 }
 private fun showHelp() {
  val body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,12,24,12) }
  val scroll=ScrollView(this)
  fun heading(value:String) { body.addView(TextView(this).apply { text=value; textSize=17f; setPadding(0,18,0,6) }) }
  fun paragraph(value:String) { body.addView(TextView(this).apply { text=value; textSize=14f; setPadding(0,4,0,8) }) }
  fun command(title:String,value:String) {
   heading(title)
   val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=android.view.Gravity.CENTER_VERTICAL }
   val commandText=TextView(this)
   commandText.text=value
   commandText.textSize=12f
   commandText.setTextIsSelectable(true)
   commandText.setPadding(10,10,10,10)
   commandText.setBackgroundColor(0xFFE2E8F0.toInt())
   commandText.layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f)
   row.addView(commandText)
   row.addView(Button(this).apply { text="کپی"; setOnClickListener { copyText(value,title) } })
   body.addView(row)
  }
  heading("راهنمای راه‌اندازی NPM Builder")
  paragraph("برای Build سایت، Termux و Node.js همچنان لازم است؛ اما بخش ADB مستقیماً داخل NPM Builder کار می‌کند و برای Pair و نصب APK به Termux یا کامپیوتر نیاز ندارد.")
  heading("۱. آماده‌سازی Termux")
  command("به‌روزرسانی و نصب Node/OpenSSL","pkg update && pkg upgrade -y && pkg install nodejs-lts openssl -y")
  command("بررسی نسخه‌ها","node -v && npm -v")
  command("دسترسی حافظه","termux-setup-storage")
  command("ساخت پوشه کاری","mkdir -p ~/storage/shared/Download/NpmBuilder")
  command("بازکردن تنظیمات Termux","mkdir -p ~/.termux && nano ~/.termux/termux.properties")
  paragraph("داخل فایل بازشده این خط را اضافه کنید، ذخیره کنید و از nano خارج شوید:")
  command("تنظیم اجازه فرمان خارجی","allow-external-apps=true")
  command("بارگذاری مجدد تنظیمات","termux-reload-settings")
  heading("۲. مجوز اندروید")
  paragraph("مجوز RUN_COMMAND باید برای NpmBuilder فعال باشد. اگر صفحه مجوزها این مورد را نشان نمی‌دهد، از دستور ADB زیر در PowerShell استفاده کنید. دستگاه باید به‌درستی با adb devices شناسایی شده باشد.")
  command("اعطای مجوز به کاربر اصلی اندروید","adb shell pm grant --user 0 com.sdprojectgh.chatgptnpm com.termux.permission.RUN_COMMAND")
  command("بررسی مجوز","adb shell dumpsys package com.sdprojectgh.chatgptnpm | findstr /i RUN_COMMAND")
  paragraph("خروجی مورد انتظار شامل granted=true است. User 0 کاربر اصلی است؛ User 150 در دستگاه شما Secure Folder سامسونگ است.")
  heading("۳. اتصال ADB از ویندوز (اختیاری)")
  command("دیدن دستگاه‌ها","adb devices")
  command("جفت‌سازی Wireless debugging","adb pair IP:PAIRING_PORT")
  command("اتصال پس از جفت‌سازی","adb connect IP:PORT")
  command("قطع اتصال‌ها","adb disconnect")
  command("راه‌اندازی مجدد ADB","adb kill-server && adb start-server")
  heading("۴. دسترسی فایل و اجرای برنامه")
  paragraph("در تنظیمات اندروید برای NpmBuilder دسترسی مدیریت همه فایل‌ها را فعال کنید. برای Termux نیز اگر سیستم درخواست نمایش روی برنامه‌های دیگر کرد، گزینه Appear on top را فقط در صورت نیاز و با تأیید خودتان فعال کنید. سپس در NpmBuilder فایل ZIP را انتخاب کنید، پوشه خروجی را تعیین کنید و Build را بزنید.")
  heading("۵. خطاهای رایج")
  paragraph("اگر node خطای libcrypto.so.4 داد، Termux را به‌روزرسانی کنید و Node/OpenSSL را دوباره نصب کنید. اگر Vite پیدا نشد، لاگ نصب را بررسی کنید؛ اپ جدید نصب وابستگی‌ها را در پوشه خصوصی Termux انجام می‌دهد و مسیر node_modules/.bin را به PATH اضافه می‌کند. پروژه‌هایی که وابستگی native مخصوص Linux/PC دارند ممکن است روی Android قابل ساخت نباشند.")
  command("نصب مجدد Node و OpenSSL","pkg reinstall openssl nodejs-lts -y")
  command("نمایش لاگ Build","cat ~/storage/shared/Download/NpmBuilder/build.log")
  command("مشاهده وضعیت","cat ~/storage/shared/Download/NpmBuilder/status.txt")
  scroll.addView(body)
  AlertDialog.Builder(this).setTitle("راهنما و دستورات").setView(scroll).setPositiveButton("بستن",null).show()
 }
 private fun toast(message:String)=Toast.makeText(this,message,Toast.LENGTH_LONG).show()
}
