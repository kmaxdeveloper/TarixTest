package uz.kmax.tarixtest.presentation.ui.fragment.main.content

import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.tarixtest.R
import uz.kmax.tarixtest.data.tools.tools.onFragmentBackPressed
import uz.kmax.tarixtest.databinding.FragmentBookBinding
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class BookFragment(private var bookPath : String, private var bookName : String) : BaseFragmentWC<FragmentBookBinding>(FragmentBookBinding::inflate) {
    override fun onViewCreated() {
        binding.toolbar.title = bookName

        // PDF faylni xavfsiz ochish uchun cachega nusxalash
        val cacheFile = copyToCache(bookPath)
        if (cacheFile != null && cacheFile.exists()) {
            binding.pdfViewer.initWithFile(cacheFile)
        } else {
            android.widget.Toast.makeText(requireContext(), "Faylni ochib bo'lmadi", android.widget.Toast.LENGTH_SHORT).show()
        }

        binding.toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_share -> {
                    sharePdf(File(bookPath))
                    true
                }
                else -> false
            }
        }

        binding.toolbar.setNavigationOnClickListener {
            startMainFragment(BookListFragment())
        }

        onFragmentBackPressed {
            startMainFragment(BookListFragment())
        }
    }

    private fun copyToCache(path: String): File? {
        return try {
            val inputStream: InputStream? = if (path.startsWith("content://")) {
                requireContext().contentResolver.openInputStream(Uri.parse(path))
            } else {
                File(path).inputStream()
            }
            
            val tempFile = File(requireContext().cacheDir, "temp_book.pdf")
            val outputStream = FileOutputStream(tempFile)
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun sharePdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.provider", file)
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "application/pdf"
            intent.putExtra(Intent.EXTRA_STREAM, uri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(intent, "Kitobni ulashish"))
        } catch (e: Exception) {
            android.widget.Toast.makeText(requireContext(), "Ulashishda xatolik: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
