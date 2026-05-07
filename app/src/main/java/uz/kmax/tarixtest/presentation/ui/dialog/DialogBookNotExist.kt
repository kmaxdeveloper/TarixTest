package uz.kmax.tarixtest.presentation.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import uz.kmax.tarixtest.databinding.DialogBookExistBinding

class DialogBookNotExist {
    private var downloadNow : ((type : Int)-> Unit)? = null
    fun setOnDownloadNowListener(f: (type : Int)-> Unit){ downloadNow = f }

    lateinit var binding: DialogBookExistBinding
    lateinit var dialog: Dialog
    private var type = 1

    fun show(context: Context,bookSize : String){
        dialog = Dialog(context,android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        binding = DialogBookExistBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)
        binding.bookSizeText.text = "Kitob hajmi : $bookSize"

        binding.downloadBook.setOnClickListener {
            downloadNow?.invoke(type)
            binding.downloadLayout.visibility = View.VISIBLE
        }

        binding.dismissDownload.setOnClickListener {
            type = 1
            dialog.dismiss()
        }

        
        dialog.window?.setFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
        dialog.window?.decorView?.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
        dialog.show()
        dialog.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
    }

    fun downloadProgress(progress : Int){
        binding.progressDownload.progress = progress
        binding.progressPercentDownload.text = "$progress %"
    }

    fun setDownloadInfo(info : String){
        binding.downloadInfo.text = info
    }

    fun dismissDialog(){
        dialog.dismiss()
    }

    fun setType(newType : Int,text : String){
        type = newType
        binding.downloadBook.text = text
    }
}
