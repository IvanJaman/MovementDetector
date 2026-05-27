#include "BluetoothSerial.h"

BluetoothSerial SerialBT;

const int PIR_PIN = 13;

bool lastState = LOW;

void setup() {
  Serial.begin(115200);
  pinMode(PIR_PIN, INPUT);

  SerialBT.begin("ESP32_MOTION_SENSOR");

  delay(30000); 
  Serial.println("Ready");
}

void loop() {
  bool state = digitalRead(PIR_PIN);

  if (state != lastState) {

    if (state == HIGH) {
      Serial.println("Motion detected");
      SerialBT.println("MOTION_DETECTED");
    } else {
      Serial.println("Motion ended");
      SerialBT.println("MOTION_ENDED");
    }

    lastState = state;
  }

  delay(100);
}