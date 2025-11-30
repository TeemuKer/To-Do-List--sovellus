package com.example.kauppalista

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class ApiTiedot : AppCompatActivity() {

    private val apiKey = "9413793a9ebe4bbfb8b120709252401" // Mun API avain
    private val baseUrl = "https://api.weatherapi.com/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_api_tiedot)

        // Initioidaan bottom navi
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Laitetaan oikea kohta bottom navista "korostetuksi"
        bottomNavigationView.selectedItemId = R.id.apiTiedot

        // Bottom navin toiminnallisuus
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.mainActivity -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.apiTiedot -> {
                    // Olet jo täällä, ei tarvi mennä mihinkään
                    true
                }
                R.id.toDoList -> {
                    startActivity(Intent(this, ToDoList::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        val cityInput = findViewById<EditText>(R.id.cityInput) // kenttä, johon kirjoitetaan kaupunki
        val fetchWeatherButton = findViewById<Button>(R.id.fetchWeatherButton) // nappi, jolla haetaan tiedot
        val weatherInfo = findViewById<TextView>(R.id.weatherInfo) // ruutu, johon tulee tiedot

        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val weatherService = retrofit.create(WeatherService::class.java)

        // Käännetään vastaukset Weather API:lta suomeksi manuaalisten käännöksien avulla
        fun translateConditionToFinnish(condition: String): String {
            val translations = mapOf(
                // Sadetilat
                "Light rain" to "Kevyt sade",
                "Heavy rain" to "Kova sade",
                "Moderate rain" to "Kohtalainen sade",
                "Drizzle" to "Tihkusade",
                "Rain shower" to "Sade kuuro",

                // Lumisadetilat
                "Snow" to "Lumi",
                "Light snow" to "Kevyt lumi",
                "Heavy snow" to "Kova lumisade",
                "Snow shower" to "Lumikuuro",
                "Sleet" to "Räntä",
                "Moderate snow" to "Hieman lunta",

                // Tuulisettilat
                "Windy" to "Tuulista",
                "Strong winds" to "Voimakas tuuli",
                "Gale" to "Myrskytuuli",

                // Myrskytilat
                "Thunderstorm" to "Ukkosmyrsky",
                "Hail" to "Rakeita",
                "Lightning" to "Salamointi",
                "Storm" to "Myrsky",

                // Pilvisettilat
                "Sunny" to "Aurinkoinen",
                "Partly cloudy" to "Osittain pilvinen",
                "Mostly sunny" to "Enimmäkseen aurinkoista",
                "Mostly cloudy" to "Enimmäkseen pilvistä",
                "Overcast" to "Pilvinen",
                "Cloudy" to "Pilvistä",
                "Mist" to "Sumuista",
                "Foggy" to "Sumuinen",

                // Lämpötilat
                "Hot" to "Kuuma",
                "Cold" to "Kylmä",
                "Freezing" to "Pakkasta",

                // Harvinaisia juttuja
                "Blizzard" to "Lumimyrsky",
                "Humid" to "Kostea",
                "Dry" to "Kuiva",
                "Freezing rain" to "Jäätävä sade",
                "Ice pellets" to "Jääkiteitä",
                "Sandstorm" to "Hiekkamyrsky",
                "Dust storm" to "Hiekkamyrsky",
                "Smoke" to "Savua",
                "Ashfall" to "Tuhkasade",

                // Auringontilat
                "Clear" to "Selkeä",
                "Dawn" to "Aamunkoitto",
                "Dusk" to "Iltahämärä",
                "Sunrise" to "Auringonnousu",
                "Sunset" to "Auringonlasku"
            )
            return translations[condition] ?: condition // Return the original if no translation is found
        }

        fun updateBackgroundBasedOnWeather(condition: String) {
            val mainLayout = findViewById<ConstraintLayout>(R.id.main)
            when {
                condition.contains("Sunny", ignoreCase = true) -> mainLayout.setBackgroundResource(R.drawable.sunny_background)
                condition.contains("Rain", ignoreCase = true) -> mainLayout.setBackgroundResource(R.drawable.rainy_background)
                condition.contains("Snow", ignoreCase = true) -> mainLayout.setBackgroundResource(R.drawable.snowy_background)
                condition.contains("Overcast", ignoreCase = true) -> mainLayout.setBackgroundResource(R.drawable.overcast_background)
                else -> mainLayout.setBackgroundResource(R.drawable.default_background) // Default fallback
            }
        }

        // Nappi listerni tietojen hakemiselle
        fetchWeatherButton.setOnClickListener {
            val city = cityInput.text.toString().trim()

            if (city.isNotEmpty()) {
                // API kutsu sisältää taustan muutoksen ja suomeksi kääntämisen
                weatherService.getCurrentWeather(apiKey, city).enqueue(object : Callback<WeatherResponse> {
                    override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                        if (response.isSuccessful) {
                            val weatherResponse = response.body()
                            if (weatherResponse != null) {
                                val condition = weatherResponse.current.condition.text
                                val translatedCondition = translateConditionToFinnish(condition)
                                updateBackgroundBasedOnWeather(condition)
                                val weatherDetails = """
                                    Sijainti: ${weatherResponse.location.name}, ${weatherResponse.location.country}
                                    Lämpötila: ${weatherResponse.current.temp_c}°C
                                    Sään tila: $translatedCondition
                                """.trimIndent()
                                weatherInfo.text = weatherDetails
                            }
                        } else {
                            weatherInfo.text = "Valitettavasti kaupungille $city ei löytynyt säätietoja"
                        }
                    }

                    override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                        Log.e("ApiTiedot", "API kutsu epäonnistui", t)
                        weatherInfo.text = "Error: ${t.message}"
                    }
                })
            } else {
                weatherInfo.text = "Kirjoita oikea kaupungin nimi."
            }
        }
    }
}



