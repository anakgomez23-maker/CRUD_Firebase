package com.example.firebase_crud

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase_crud.model.Persona
import com.example.firebase_crud.ui.theme.Firebase_CRUDTheme
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Firebase_CRUDTheme {
                PantallaPrincipal()
            }
        }
    }
}

@Composable
fun FormularioPersona(
    nombre: String, onNombreChange: (String) -> Unit,
    apellidos: String, onApellidosChange: (String) -> Unit,
    correo: String, onCorreoChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    mostrarErrores: Boolean,
    personas: List<Persona>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = nombre,
            onValueChange = onNombreChange,
            label = { Text("Nombre") },
            isError = mostrarErrores && nombre.isBlank(),
            supportingText = {
                if (mostrarErrores && nombre.isBlank()) Text("Required")
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = apellidos,
            onValueChange = onApellidosChange,
            label = { Text("Apellidos") },
            isError = mostrarErrores && apellidos.isBlank(),
            supportingText = {
                if (mostrarErrores && apellidos.isBlank()) Text("Required")
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = correo,
            onValueChange = onCorreoChange,
            label = { Text("Correo") },
            isError = mostrarErrores && correo.isBlank(),
            supportingText = {
                if (mostrarErrores && correo.isBlank()) Text("Required")
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = mostrarErrores && password.isBlank(),
            supportingText = {
                if (mostrarErrores && password.isBlank()) Text("Required")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Lista de Personas",
            fontSize = 30.sp,
            modifier = Modifier
                .padding(10.dp)
                .align(Alignment.CenterHorizontally)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(personas) { persona ->
                Text(
                    text = persona.toString(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                )
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    onAgregar: () -> Unit,
    onGuardar: () -> Unit,
    onEliminar: () -> Unit
) {
    TopAppBar(
        title = { Text("Firebase_CRUD") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF000000),
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
        actions = {
            IconButton(onClick = onAgregar) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = "Agregar")
            }
            IconButton(onClick = onGuardar) {
                Icon(painterResource(R.drawable.ic_save), contentDescription = "Guardar")
            }
            IconButton(onClick = onEliminar) {
                Icon(painterResource(R.drawable.ic_delete), contentDescription = "Eliminar")
            }
        }
    )
}

@Composable
fun PantallaPrincipal() {
    val context = LocalContext.current
    val databaseReference = remember { FirebaseDatabase.getInstance().reference }

    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mostrarErrores by remember { mutableStateOf(false) }
    val personas = remember { mutableStateListOf<Persona>() }

    DisposableEffect(Unit) {
        val ref = databaseReference.child("Persona")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                personas.clear()
                for (obj in snapshot.children) {
                    val p = obj.getValue(Persona::class.java)
                    if (p != null) personas.add(p)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
        ref.addValueEventListener(listener)
        onDispose { ref.removeEventListener(listener) }
    }

    fun limpiarCajas() {
        nombre = ""
        apellidos = ""
        correo = ""
        password = ""
        mostrarErrores = false
    }

    fun hayCamposVacios(): Boolean =
        nombre.isBlank() || apellidos.isBlank() || correo.isBlank() || password.isBlank()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            BarraSuperior(
                onAgregar = {
                    if (hayCamposVacios()) {
                        mostrarErrores = true
                    } else {
                        val p = Persona()
                        p.setUid(UUID.randomUUID().toString())
                        p.setNombre(nombre)
                        p.setApellidos(apellidos)
                        p.setCorreo(correo)
                        p.setPassword(password)
                        databaseReference.child("Persona").child(p.getUid()).setValue(p)
                        Toast.makeText(context, "Agregado", Toast.LENGTH_LONG).show()
                        limpiarCajas()
                    }
                },
                onGuardar = {
                    Toast.makeText(context, "Actualizado", Toast.LENGTH_LONG).show()
                },
                onEliminar = {
                    Toast.makeText(context, "Eliminado", Toast.LENGTH_LONG).show()
                }
            )
        }
    ) { innerPadding ->
        FormularioPersona(
            nombre = nombre, onNombreChange = { nombre = it },
            apellidos = apellidos, onApellidosChange = { apellidos = it },
            correo = correo, onCorreoChange = { correo = it },
            password = password, onPasswordChange = { password = it },
            mostrarErrores = mostrarErrores,
            personas = personas,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PantallaPreview() {
    Firebase_CRUDTheme {
        FormularioPersona(
            nombre = "", onNombreChange = {},
            apellidos = "", onApellidosChange = {},
            correo = "", onCorreoChange = {},
            password = "", onPasswordChange = {},
            mostrarErrores = false,
            personas = listOf(
                Persona().apply { nombre = "Ana" }, //correo = "ana@correo.com" },
                Persona().apply { nombre = "Luis" } //correo = "luis@correo.com" }
            )
        )
    }
}