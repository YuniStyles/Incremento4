package com.utp.incremento5

import android.app.DatePickerDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class MainActivity : AppCompatActivity() {

    private lateinit var btnFecha: Button
    private lateinit var txtFecha: TextView
    private lateinit var timePicker: TimePicker
    private lateinit var tvHoraDisplay: TextView
    private lateinit var npSistolica: NumberPicker
    private lateinit var npDiastolica: NumberPicker
    private lateinit var npPulso: NumberPicker
    private lateinit var rgBrazo: RadioGroup
    private lateinit var btnAnalizar: Button
    private lateinit var cardResultado: CardView
    private lateinit var tvFechaRes: TextView
    private lateinit var tvHoraRes: TextView
    private lateinit var tvSistolicaRes: TextView
    private lateinit var tvDiastolicaRes: TextView
    private lateinit var tvPulsoRes: TextView
    private lateinit var tvBrazoRes: TextView
    private lateinit var tvClasificacion: TextView
    private lateinit var tvNota: TextView

    private var fechaSeleccionada: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnFecha       = findViewById(R.id.btnFecha)
        txtFecha       = findViewById(R.id.btnFechaText)
        timePicker     = findViewById(R.id.timePicker)
        tvHoraDisplay  = findViewById(R.id.tvHoraDisplay)
        npSistolica    = findViewById(R.id.npSistolica)
        npDiastolica   = findViewById(R.id.npDiastolica)
        npPulso        = findViewById(R.id.npPulso)
        rgBrazo        = findViewById(R.id.rgBrazo)
        btnAnalizar    = findViewById(R.id.btnAnalizar)
        cardResultado  = findViewById(R.id.cardResultado)
        tvFechaRes     = findViewById(R.id.tvFechaRes)
        tvHoraRes      = findViewById(R.id.tvHoraRes)
        tvSistolicaRes = findViewById(R.id.tvSistolicaRes)
        tvDiastolicaRes= findViewById(R.id.tvDiastolicaRes)
        tvPulsoRes     = findViewById(R.id.tvPulsoRes)
        tvBrazoRes     = findViewById(R.id.tvBrazoRes)
        tvClasificacion= findViewById(R.id.tvClasificacion)
        tvNota         = findViewById(R.id.tvNota)

        timePicker.setIs24HourView(true)

        npSistolica.minValue = 80
        npSistolica.maxValue = 200

        npDiastolica.minValue = 40
        npDiastolica.maxValue = 130

        npPulso.minValue = 40
        npPulso.maxValue = 180

        actualizarHoraDisplay()
        timePicker.setOnTimeChangedListener { _, _, _ -> actualizarHoraDisplay() }

        btnFecha.setOnClickListener { mostrarDatePicker() }
        btnAnalizar.setOnClickListener { analizarMedicion() }
    }

    private fun actualizarHoraDisplay() {
        val hora = String.format("%02d:%02d", timePicker.hour, timePicker.minute)
        tvHoraDisplay.text = hora
    }

    private fun mostrarDatePicker() {
        val calendario = java.util.Calendar.getInstance()
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                fechaSeleccionada = "$dayOfMonth/${month + 1}/$year"
                txtFecha.text = fechaSeleccionada
            },
            calendario.get(java.util.Calendar.YEAR),
            calendario.get(java.util.Calendar.MONTH),
            calendario.get(java.util.Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun analizarMedicion() {
        if (fechaSeleccionada == null) {
            Toast.makeText(this, "Debe seleccionar una fecha", Toast.LENGTH_SHORT).show()
            return
        }
        if (rgBrazo.checkedRadioButtonId == -1) {
            Toast.makeText(this, "Debe seleccionar el brazo de medición", Toast.LENGTH_SHORT).show()
            return
        }

        val sistolica  = npSistolica.value
        val diastolica = npDiastolica.value
        val pulso      = npPulso.value
        val hora       = String.format("%02d:%02d", timePicker.hour, timePicker.minute)
        val brazo      = findViewById<RadioButton>(rgBrazo.checkedRadioButtonId).text.toString()
        val clasificacion = clasificarPresion(sistolica, diastolica)

        tvFechaRes.text      = fechaSeleccionada
        tvHoraRes.text       = hora
        tvSistolicaRes.text  = "$sistolica mmHg"
        tvDiastolicaRes.text = "$diastolica mmHg"
        tvPulsoRes.text      = "$pulso BPM"
        tvBrazoRes.text      = brazo
        tvClasificacion.text = clasificacion.uppercase()
        tvNota.text          = obtenerNota(clasificacion)

        val badgeColor = obtenerColor(clasificacion)
        val shape = GradientDrawable()
        shape.shape = GradientDrawable.RECTANGLE
        shape.cornerRadius = 12f
        shape.setColor(badgeColor)
        tvClasificacion.background = shape

        cardResultado.visibility = android.view.View.VISIBLE
    }

    private fun clasificarPresion(sistolica: Int, diastolica: Int): String {
        return when {
            sistolica < 90 || diastolica < 60              -> "Presión baja"
            sistolica in 90..119 && diastolica in 60..79   -> "Presión normal"
            sistolica in 120..129 && diastolica < 80       -> "Presión elevada"
            else                                           -> "Hipertensión"
        }
    }

    private fun obtenerNota(clasificacion: String): String {
        return when (clasificacion) {
            "Presión baja"    -> "Sus valores están por debajo del rango normal. Consulte a un médico si experimenta mareos o fatiga."
            "Presión normal"  -> "Su presión está en un rango saludable. Mantenga un estilo de vida activo."
            "Presión elevada" -> "Sus valores indican presión elevada. Adopte hábitos saludables y monitoree regularmente."
            else              -> "Sus valores indican hipertensión. Consulte a un médico de inmediato."
        }
    }

    private fun obtenerColor(clasificacion: String): Int {
        return when (clasificacion) {
            "Presión baja"    -> Color.parseColor("#378ADD")
            "Presión normal"  -> Color.parseColor("#2EC27E")
            "Presión elevada" -> Color.parseColor("#EF9F27")
            else              -> Color.parseColor("#E24B4A")
        }
    }
}
