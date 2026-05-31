package ru.netology.nmedia.activity
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import ru.netology.nmedia.R
import ru.netology.nmedia.viewmodel.SignUpViewModel
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.fragment.findNavController
import java.io.File

@AndroidEntryPoint
class FragmentSignUp : Fragment(R.layout.fragment_sign_up) {

    private val viewModel: SignUpViewModel by viewModels()
    private var photoUri: Uri? = null
    private var photoFile: File? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val login = view.findViewById<EditText>(R.id.login)
        val name = view.findViewById<EditText>(R.id.name)
        val pass = view.findViewById<EditText>(R.id.pass)
        val button = view.findViewById<Button>(R.id.signUp)
        val pickPhoto = view.findViewById<Button>(R.id.pickPhoto)
        val signIn = view.findViewById<TextView>(R.id.signIn)

        signIn.setOnClickListener {
            findNavController().navigate(R.id.fragmentSignIn)
        }
        val pickPhotoLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri ?: return@registerForActivityResult

            photoUri = uri

            val file = File(requireContext().cacheDir, "avatar.jpg")

            requireContext().contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            photoFile = file
        }

        pickPhoto.setOnClickListener {
            pickPhotoLauncher.launch("image/*")
        }


        button.setOnClickListener {
            viewModel.signUp(
                login = login.text.toString().trim(),
                name = name.text.toString().trim(),
                pass = pass.text.toString(),
                file = photoFile
            )
        }

        viewModel.success.observe(viewLifecycleOwner) {
            findNavController().popBackStack()
        }

        viewModel.state.observe(viewLifecycleOwner) { st ->
            button.isEnabled = !st.loading
            if (st.error) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.signup_user_exists),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}