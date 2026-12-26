package xyz.opcal.demo.configuration;

import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.LongDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.kafka.autoconfigure.KafkaConfigBuilder;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

@Configuration
public class KafkaConfiguration {

	@Bean
	public NewTopic newUser() {
		return TopicBuilder.name("kf_new_user").partitions(3).replicas(1).build();
	}

	@Bean
	public NewTopic topicAgeCount() {
		return TopicBuilder.name("kf_new_user_age_count").partitions(3).replicas(1).build();
	}

	/**
	 * The {@code kf_new_user_age_count} topic is written by the Kafka Streams
	 * {@code userProcessor} function with {@code Serdes.String()} keys and
	 * {@code Serdes.Long()} values (8-byte binary longs). Boot's default
	 * {@code StringDeserializer} for both key and value therefore cannot be
	 * used for this listener: it delivers {@code String}s where the handler
	 * expected raw bytes (ClassCastException) and would corrupt the binary
	 * long values. Use a dedicated factory with matching deserializers.
	 */
	@Bean
	ConcurrentKafkaListenerContainerFactory<String, Long> ageCountKafkaListenerContainerFactory(
			KafkaProperties kafkaProperties) {
		Map<String, Object> consumerProperties = KafkaConfigBuilder.of(kafkaProperties).consumer().build();
		consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, LongDeserializer.class);
		ConcurrentKafkaListenerContainerFactory<String, Long> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(new DefaultKafkaConsumerFactory<>(consumerProperties));
		return factory;
	}

}
