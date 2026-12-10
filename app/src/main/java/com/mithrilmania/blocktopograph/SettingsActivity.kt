package com.mithrilmania.blocktopograph

import android.content.DialogInterface
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Html
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.mithrilmania.blocktopograph.worldlist.PathNotePrefs
import java.io.File

class SettingsActivity : AppCompatActivity() {
    lateinit var prefs: PathNotePrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        prefs = PathNotePrefs(this)
    }
    override fun onDestroy() {
        super.onDestroy()
    }

    public fun onClickAddWorldListButton(view: View) {
        val listPathText = EditText(this@SettingsActivity)
        listPathText.setHint(R.string.storage_path_here)
        val remarkText = EditText(this@SettingsActivity)
        remarkText.setHint(R.string.remark_here)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 30, 50, 0)
        layout.addView(listPathText)
        layout.addView(remarkText)

        val activity: SettingsActivity = this
        AlertDialog.Builder(this@SettingsActivity)
            .setTitle(R.string.add_world_list_directory)
            .setView(layout)
            .setPositiveButton(
                android.R.string.ok,
                DialogInterface.OnClickListener { dialog: DialogInterface?, whichButton: Int ->
                    val pathEditable = listPathText.getText()
                    var path = if (pathEditable == null || pathEditable.toString()
                            .isEmpty()
                    ) null else pathEditable.toString()
                    if (path == null) {
                        return@OnClickListener  //no path, no world
                    }
                    var worldListFolder = File(path)
                    val filePath2: File
                    if (path.contains("Android/data")) {
                        val path2 = path.replace("Android/data", "Android/\u200Bdata")
                        filePath2 = File(path2)
                        if (filePath2.exists()) {
                            worldListFolder = filePath2
                            path = path2
                        }
                    }
                    if (worldListFolder.exists() && worldListFolder.canRead()) {
                        val remark = remarkText.getText().toString()
                        val oldNote: String? = prefs.getNote(path)
                        if (oldNote == null) {
                            prefs.add(path, remark)
                            //                                        Toast.makeText(activity, R.string.general_done, Toast.LENGTH_SHORT).show();
                            AlertDialog.Builder(activity)
                                .setTitle(R.string.general_done)
                                .setMessage(
                                    getString(
                                        R.string.add_world_list_directory_done,
                                        path,
                                        remark
                                    ) + getString(R.string.list_directory_delete_tip)
                                )
                                .show()

                        } else {
                            prefs.removeByPath(path)
                            AlertDialog.Builder(activity)
                                .setTitle(R.string.general_delete)
                                .setMessage(
                                    getString(
                                        R.string.add_world_list_directory_done,
                                        path,
                                        oldNote
                                    )
                                )
                                .show()
                        }
                    } else {
                        Toast.makeText(activity, R.string.listpath_is_not_exist, Toast.LENGTH_SHORT)
                            .show()
                    }
                }).show()
    }

    public fun onClickAboutButton(view: View) {
        val builder = AlertDialog.Builder(this)
        val msg = TextView(this)
        msg.ellipsize = TextUtils.TruncateAt.MARQUEE
        val dpi = getResources().displayMetrics.density
        msg.setPadding((19 * dpi).toInt(), (5 * dpi).toInt(), (14 * dpi).toInt(), (5 * dpi).toInt())
        msg.setMaxLines(20)
        msg.movementMethod = LinkMovementMethod.getInstance()
        msg.setText(R.string.app_about)
        builder.setView(msg)
            .setTitle(R.string.action_about)
            .setCancelable(true)
            .setNeutralButton(android.R.string.ok, null)
            .show()
    }

    public fun onClickHelpButton(view: View) {
        val builder = AlertDialog.Builder(this)
        val msg = TextView(this)
        val dpi = getResources().displayMetrics.density
        msg.setPadding((19 * dpi).toInt(), (5 * dpi).toInt(), (14 * dpi).toInt(), (5 * dpi).toInt())
        msg.setMaxLines(20)
        msg.movementMethod = LinkMovementMethod.getInstance()
        msg.setText(R.string.app_help)
        builder.setView(msg)
            .setTitle(R.string.action_help)
            .setCancelable(true)
            .setNeutralButton(android.R.string.ok, null)
            .show()
    }

    public fun onClickChangelogButton(view: View) {

        val builder = AlertDialog.Builder(this)
        val msg = TextView(this)
        val dpi = getResources().displayMetrics.density
        msg.setPadding((19 * dpi).toInt(), (5 * dpi).toInt(), (14 * dpi).toInt(), (5 * dpi).toInt())
        msg.setMaxLines(20)
        msg.movementMethod = LinkMovementMethod.getInstance()
        val info: PackageInfo
        try {
            info = applicationContext.packageManager
                .getPackageInfo(applicationContext.packageName, 0)
        } catch (e: PackageManager.NameNotFoundException) {
            throw RuntimeException(e)
        }
        val versionName = info.versionName
        val content = String.format(getResources().getString(R.string.app_changelog), versionName)
        msg.text = Html.fromHtml(content, Html.FROM_HTML_MODE_LEGACY)
        builder.setView(msg)
            .setTitle(R.string.action_changelog)
            .setCancelable(true)
            .setNeutralButton(android.R.string.ok, null)
            .show()
    }
}