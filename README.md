# Katalon API & Kafka Technical Assessment

Proyek pengujian otomatis menggunakan **Katalon Studio** untuk memenuhi skenario uji kemampuan teknis:
1. **RESTful API (Producer & Consumer)** — Katalon bertindak sebagai *producer* (mengirim request `POST` dengan payload JSON dan memvalidasi response) sekaligus *consumer* (mengirim request `GET` serta memvalidasi data response)[cite: 1].
2. **Apache Kafka (Consumer)** — Katalon bertindak sebagai *consumer* yang berlangganan (*subscribe*) ke topic Kafka, melakukan *polling* pesan, mengurai payload JSON/teks, serta memvalidasi isi pesan[cite: 1].

## Prasyarat

* **Katalon Studio**
* **Docker & Docker Compose** (untuk menjalankan Kafka broker lokal)
* **Git**
* **JAR Dependencies** di folder `Drivers/`
  * `kafka-clients-3.8.0.jar`
  * `slf4j-api-2.0.16.jar`
  * `slf4j-simple-2.0.16.jar`

## Struktur Proyek

```text
├── docker-compose.yml
├── read.md
├── .gitignore
├── Include/
│   └── config/
│       └── test_config.json
├── Drivers/
├── Keywords/
│   └── apiHelper/
│       ├── apiTestHelper.groovy
│       └── KafkaConsumerHelper.groovy
├── Object Repository/
│   └── RestApi/
│       ├── CreateOrder_POST.rs
│       └── GetOrder_GET.rs
└── Test Cases/
    ├── TC01_RestApi_Producer_Consumer.tc
    └── TC02_Kafka_Consumer_Validation.tc
```

## Konfigurasi

Sesuaikan endpoint API dan konfigurasi Kafka pada file `Include/config/test_config.json`:

```json
{
  "api": {
    "baseUrl": "[https://jsonplaceholder.typicode.com](https://jsonplaceholder.typicode.com)",
    "createEndpoint": "/posts",
    "getEndpoint": "/posts"
  },
  "kafka": {
    "bootstrapServers": "localhost:9092",
    "topic": "orders.events",
    "groupId": "katalon-consumer-group-01",
    "pollTimeoutMs": 5000,
    "maxPolls": 10
  }
}
```

## Cara Menjalankan

### 1. Jalankan Kafka Broker Lokal
```bash
docker compose up -d
```

### 2. Buat Topic & Kirim Sample Message
Buat topic `orders.events`[cite: 3]:
```bash
docker exec -it katalon-kafka /opt/kafka/bin/kafka-topics.sh --create --topic orders.events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

Kirim contoh pesan ke topic `orders.events` (jalankan perintah berikut, lalu ketik/paste JSON di prompt `>` dan tekan `Enter`, kemudian `Ctrl + C` untuk keluar)[cite: 3, 4]:
```bash
docker exec -it katalon-kafka /opt/kafka/bin/kafka-console-producer.sh --topic orders.events --bootstrap-server localhost:9092
```
Contoh payload[cite: 3, 4]:
```json
{"orderId":"ORD-2026-001","status":"CREATED","amount":150000}
```

### 3. Jalankan Test Case di Katalon Studio
1. Buka proyek di **Katalon Studio** dan pastikan file `.jar` di `Drivers/` sudah terbaca[cite: 5].
2. Jalankan **`TC01_RestApi_Producer_Consumer`** untuk menguji alur RESTful API producer & consumer[cite: 1].
3. Jalankan **`TC02_Kafka_Consumer_Validation`** untuk menguji Kafka consumer membaca dan memvalidasi pesan dari topic `orders.events`[cite: 1, 3].

## Catatan Pengumpulan

* Pastikan repository di GitHub/GitLab disetel ke **Public** (jangan *private*)[cite: 1].
* Kirimkan tautan repository tersebut pada kolom jawaban ujian[cite: 1].