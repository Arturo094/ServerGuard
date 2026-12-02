
#define ENABLE_USER_AUTH
#define ENABLE_DATABASE

#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <FirebaseClient.h>
#include <DHT.h>

#define DHTPIN 23
#define DHTTYPE DHT11
#define LEDPIN 18

#define WIFI_SSID "TU_WIFI"
#define WIFI_PASSWORD "TU_CLAVE_WIFI"

#define API_KEY "TU_API_KEY"
#define USER_EMAIL "TU_CORREO"
#define USER_PASSWORD "TU_CONTRASENA"


#define DATABASE_URL "https://serverguard-a2c14-default-rtdb.firebaseio.com"

DHT dht(DHTPIN, DHTTYPE);

UserAuth user_auth(API_KEY, USER_EMAIL, USER_PASSWORD);
FirebaseApp app;

WiFiClientSecure ssl_client;
AsyncClientClass aClient(ssl_client);

RealtimeDatabase Database;

unsigned long ultimaLectura = 0;

bool modoManual = false;

void setup() {
  Serial.begin(115200);
  dht.begin();

  pinMode(LEDPIN, OUTPUT);
  digitalWrite(LEDPIN, LOW);

  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  Serial.println("Conectando al WiFi");

  while (WiFi.status() != WL_CONNECTED) {
    delay(1000);
    Serial.print(".");
  }

  Serial.println();
  Serial.println("WiFi conectado correctamente");

  ssl_client.setInsecure();

  initializeApp(aClient, app, getAuth(user_auth));

  app.getApp<RealtimeDatabase>(Database);
  Database.url(DATABASE_URL);
}

void loop() {
  app.loop();

  if (millis() - ultimaLectura >= 3000) {
    ultimaLectura = millis();

    float temperatura = dht.readTemperature();
    float humedad = dht.readHumidity();

    if (isnan(temperatura) || isnan(humedad)) {
      Serial.println("Error al leer el sensor");
      return;
    }

    if (app.ready()) {
      bool orden = Database.get<bool>(
        aClient, "/serverguard/modoManual");

      if (aClient.lastError().code() == 0) {
        modoManual = orden;
      }
    }

    bool alerta = temperatura >= 30 || humedad >= 70;
    bool estadoLed = alerta || modoManual;

    digitalWrite(LEDPIN, estadoLed ? HIGH : LOW);

    Serial.print("Temperatura: ");
    Serial.println(temperatura);

    Serial.print("Humedad: ");
    Serial.println(humedad);

    if (modoManual) {
      Serial.println("Modo manual - LED encendido");
    } else if (alerta) {
      Serial.println("ALERTA ACTIVA - LED encendido");
    } else {
      Serial.println("Sin alertas - LED apagado");
    }

    if (app.ready()) {
      bool tempOK = Database.set<float>(
        aClient, "/serverguard/temperatura", temperatura);

      bool humOK = Database.set<float>(
        aClient, "/serverguard/humedad", humedad);

      if (tempOK && humOK) {
        Serial.println("Datos enviados a Firebase");
      } else {
        Serial.println("Error al enviar datos");
      }
    }

    Serial.println("--------------------");
  }

  delay(1);
}
