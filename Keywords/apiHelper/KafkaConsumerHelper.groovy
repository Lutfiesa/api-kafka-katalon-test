package apiHelper

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import groovy.json.JsonSlurper
import java.time.Duration
import java.util.Properties
import java.util.List
import java.util.Map
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.apache.kafka.clients.consumer.KafkaConsumer

class KafkaConsumerHelper {

    @Keyword
    List consumeMessages(
        String bootstrapServers,
        String topic,
        String groupId,
        long pollTimeoutMs = 5000L,
        int maxPolls = 10
    ) {
        Properties props = new Properties()
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers)
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId)
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer")
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest")
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false")

        List collected = []
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)

        try {
            consumer.subscribe([topic])
            KeywordUtil.logInfo("[KAFKA CONSUMER] Langgan topic '${topic}' pada '${bootstrapServers}' (group: ${groupId})")

            int polls = 0
            while (polls < maxPolls) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(pollTimeoutMs))
                for (ConsumerRecord<String, String> record : records) {
                    def parsedValue = null
                    try {
                        parsedValue = new JsonSlurper().parseText(record.value())
                    } catch (Exception ignored) {
                        parsedValue = record.value()
                    }

                    Map<String, Object> item = [
                        partition: record.partition(),
                        offset   : record.offset(),
                        key      : record.key(),
                        rawValue : record.value(),
                        jsonValue: parsedValue
                    ]
                    collected.add(item)
                    KeywordUtil.logInfo("[KAFKA RECORD] partition=${record.partition()}, offset=${record.offset()}, key=${record.key()}, value=${record.value()}")
                }
                if (!records.isEmpty()) {
                    consumer.commitSync()
                    break
                }
                polls++
            }
        } finally {
            consumer.close()
            KeywordUtil.logInfo("[KAFKA CONSUMER] Ditutup. Jumlah mesej diterima: ${collected.size()}")
        }

        return collected
    }
}