package com.example.futbolistas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.*

data class Futbolista(val nombre: String = "", val equipo: String = "")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = FirebaseDatabase.getInstance()
        val myRef = database.getReference("futbolistas")

        setContent {
            var pantalla by remember { mutableStateOf("lista") }

            when (pantalla) {
                "lista" -> ListaFutbolistasScreen(
                    dbRef = myRef,
                    onCrearClick = { pantalla = "crear" }
                )
                "crear" -> CrearFutbolistaScreen(
                    dbRef = myRef,
                    onGuardar = { pantalla = "lista" },
                    onCancelar = { pantalla = "lista" }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaFutbolistasScreen(dbRef: DatabaseReference, onCrearClick: () -> Unit) {
    var futbolistas by remember { mutableStateOf(listOf<Futbolista>()) }

    // Escuchar cambios en Firebase
    LaunchedEffect(Unit) {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lista = mutableListOf<Futbolista>()
                for (child in snapshot.children) {
                    val jugador = child.getValue(Futbolista::class.java)
                    if (jugador != null) lista.add(jugador)
                }
                futbolistas = lista
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Futbolistas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1DB954),
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCrearClick,
                containerColor = Color(0xFF1DB954)
            ) {
                Text("+", color = Color.White, fontSize = 24.sp)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(futbolistas) { jugador ->
                TarjetaFutbolista(jugador)
            }
        }
    }
}

@Composable
fun TarjetaFutbolista(futbolista: Futbolista) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF121212),
            contentColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = futbolista.nombre,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1DB954)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = futbolista.equipo,
                fontSize = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearFutbolistaScreen(dbRef: DatabaseReference, onGuardar: () -> Unit, onCancelar: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var equipo by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Futbolista") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1DB954),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del futbolista") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = equipo,
                onValueChange = { equipo = it },
                label = { Text("Equipo") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (nombre.isNotBlank() && equipo.isNotBlank()) {
                        val nuevoJugador = Futbolista(nombre, equipo)
                        dbRef.push().setValue(nuevoJugador)
                        onGuardar()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954))
            ) {
                Text("Guardar", color = Color.White)
            }
            OutlinedButton(
                onClick = onCancelar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}
