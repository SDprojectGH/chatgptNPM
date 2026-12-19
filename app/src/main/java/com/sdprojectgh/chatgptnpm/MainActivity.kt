package com.sdprojectgh.chatgptnpm
import android.app.Activity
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
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.util.zip.ZipInputStream

class MainActivity : Activity() {
 private val zipPicker=10
 private val folderPicker=11
 private var zipUri:Uri?=null
 private var outputUri:Uri?=null
 private lateinit var status:TextView
 private lateinit var log:TextView
 private lateinit var progress:ProgressBar
 private val handler=Handler(Looper.getMainLooper())
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState); setContentView(R.layout.activity_main)
  status=findViewById(R.id.status); log=findViewById(R.id.log); progress=findViewById(R.id.progress)
  setupCopyButton(R.id.copyNode, "pkg update && pkg install nodejs-lts")
  setupCopyButton(R.id.copyStorage, "termux-setup-storage")
  setupCopyButton(R.id.copyFolder, "mkdir -p ~/storage/shared/Download/NpmBuilder")
  setupCopyButton(R.id.copyAllow, "allow-external-apps=true")
  setupCopyButton(R.id.copyProperties, "nano ~/.termux/termux.properties")
  setupCopyButton(R.id.copyReload, "termux-reload-settings")
  findViewById<Button>(R.id.chooseZip).setOnClickListener { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("application/zip").addCategory(Intent.CATEGORY_OPENABLE),zipPicker) }
  findViewById<Button>(R.id.chooseOutput).setOnClickListener { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),folderPicker) }
  findViewById<Button>(R.id.build).setOnClickListener { startBuild() }
 }
 override fun onResume() { super.onResume(); if(!Environment.isExternalStorageManager()) status.text="برای تبادل فایل با Termux، دسترسی مدیریت همه فایل‌ها را از تنظیمات فعال کنید." }
 @Deprecated("Legacy picker callback")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
  super.onActivityResult(requestCode,resultCode,data)
  if(resultCode!=RESULT_OK || data?.data==null) return
  if(requestCode==zipPicker) { zipUri=data.data; findViewById<TextView>(R.id.zipName).text=zipUri.toString() }
  else if(requestCode==folderPicker) {
   outputUri=data.data
   contentResolver.takePersistableUriPermission(outputUri!!,Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
   findViewById<TextView>(R.id.outputName).text="پوشه خروجی انتخاب شد"
  }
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
   status.text="مجوز اجرای فرمان در Termux داده نشده است. در صفحه اطلاعات برنامه، مجوزهای اضافی را باز و Run commands in Termux environment را فعال کنید."
   toast("مجوز Run commands in Termux environment را برای این اپ فعال کنید.")
   startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName")))
   return
  }
  progress.visibility=View.VISIBLE; status.text="در حال آماده‌سازی پروژه..."
  Thread {
   try {
    val shared=File("/storage/emulated/0/Download/NpmBuilder"); val project=File(shared,"project")
    shared.mkdirs(); project.deleteRecursively(); project.mkdirs(); unzipSafely(source,project)
    val root=if(File(project,"package.json").exists()) project else project.listFiles()?.firstOrNull { it.isDirectory && File(it,"package.json").exists() }
    if(root==null) throw Exception("package.json در ریشه ZIP یا یک پوشه سطح اول پیدا نشد.")
    if(root!=project) { val temp=File(shared,"project-temp"); temp.deleteRecursively(); root.copyRecursively(temp,true); project.deleteRecursively(); temp.renameTo(project) }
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
    runOnUiThread { status.text="در حال بازکردن نشست ساخت در Termux..." }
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
     File(shared,"build.log").takeIf { it.exists() }?.let { log.text=it.readText().takeLast(14000) }
     when(state) {
      "SUCCESS" -> { copyTreeToDocument(File(shared,"project/dist"),target,"dist"); progress.visibility=View.GONE; status.text="ساخت موفق بود؛ پوشه dist کپی شد." }
      "FAILED" -> { progress.visibility=View.GONE; status.text="ساخت ناموفق بود؛ گزارش خطا را بررسی کنید." }
      "WAITING" -> { if(System.currentTimeMillis()-startedAt>15000L) { progress.visibility=View.GONE; status.text="Termux فرمان را اجرا نکرد. مجوز Run commands in Termux environment برای این اپ و تنظیم allow-external-apps=true در Termux را بررسی کنید."; log.text="وضعیت هنوز WAITING است؛ فرمان به اسکریپت نرسیده. مجوز اضافی اجرای فرمان در Termux را در تنظیمات اندروید بررسی کنید. همچنین اعلان Termux را برای پیام رد شدن فرمان ببینید." } else handler.postDelayed(this,2000) }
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
  findViewById<Button>(buttonId).setOnClickListener {
   val clipboard=getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
   clipboard.setPrimaryClip(ClipData.newPlainText("Termux command",value))
   toast("کپی شد: $value")
  }
 }
 private fun toast(message:String)=Toast.makeText(this,message,Toast.LENGTH_LONG).show()
}
