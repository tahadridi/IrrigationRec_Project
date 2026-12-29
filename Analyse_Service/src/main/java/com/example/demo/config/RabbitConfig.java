package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "exchange.observation";
	public static final String QUEUE = "observation.queue";
	public static final String ROUTING_KEY = "observation.nouvelle";

	@Bean
	public TopicExchange observationExchange() {
		return new TopicExchange(EXCHANGE);
	}

	@Bean
	public Queue observationQueue() {
		return new Queue(QUEUE);
	}

	@Bean
	public Binding observationBinding(TopicExchange observationExchange, Queue observationQueue) {
		return BindingBuilder.bind(observationQueue)
				.to(observationExchange)
				.with(ROUTING_KEY);
	}

	@Bean
	public MessageConverter convertisseur() {
		return new JacksonJsonMessageConverter();
	}
}
