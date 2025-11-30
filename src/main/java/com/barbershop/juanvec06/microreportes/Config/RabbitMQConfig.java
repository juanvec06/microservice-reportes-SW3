package com.barbershop.juanvec06.microreportes.Config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // === CONSTANTES ===
    public static final String BARBER_EXCHANGE = "barber.exchange";
    public static final String SERVICE_EXCHANGE = "service.exchange";
    public static final String RESERVATION_EXCHANGE = "reservation.exchange";
    public static final String WORKSHIFT_EXCHANGE = "workshift.exchange";

    public static final String REPORTES_BARBER_QUEUE = "reportes.barber.queue";
    public static final String REPORTES_SERVICE_QUEUE = "reportes.service.queue";
    public static final String REPORTES_RESERVATION_QUEUE = "reportes.reservation.queue";
    public static final String REPORTES_WORKSHIFT_QUEUE = "reportes.workshift.queue";

    // === CONFIGURACIÓN JSON ===
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    // === EXCHANGES (Declaración para asegurar existencia) ===
    @Bean
    public TopicExchange barberExchange() {
        return new TopicExchange(BARBER_EXCHANGE);
    }

    @Bean
    public TopicExchange serviceExchange() {
        return new TopicExchange(SERVICE_EXCHANGE);
    }

    @Bean
    public TopicExchange reservationExchange() {
        return new TopicExchange(RESERVATION_EXCHANGE);
    }

    @Bean
    public TopicExchange workshiftExchange() {
        return new TopicExchange(WORKSHIFT_EXCHANGE);
    }
    // === COLAS Y BINDINGS ===

    // 1. Barberos
    @Bean
    public Queue reportesBarberQueue() {
        return new Queue(REPORTES_BARBER_QUEUE, true);
    }

    @Bean
    public Binding bindingBarberEvents(Queue reportesBarberQueue, TopicExchange barberExchange) {
        return BindingBuilder.bind(reportesBarberQueue).to(barberExchange).with("barber.#");
    }

    // 2. Servicios
    @Bean
    public Queue reportesServiceQueue() {
        return new Queue(REPORTES_SERVICE_QUEUE, true);
    }

    @Bean
    public Binding bindingServiceEvents(Queue reportesServiceQueue, TopicExchange serviceExchange) {
        return BindingBuilder.bind(reportesServiceQueue).to(serviceExchange).with("service.#");
    }

    // 3. Reservas
    @Bean
    public Queue reportesReservationQueue() {
        return new Queue(REPORTES_RESERVATION_QUEUE, true);
    }

    @Bean
    public Binding bindingReservationEvents(Queue reportesReservationQueue, TopicExchange reservationExchange) {
        return BindingBuilder.bind(reportesReservationQueue).to(reservationExchange).with("reservation.#");
    }

    // 4. Turnos
    @Bean
    public Queue reportesWorkshiftQueue() {
        return new Queue(REPORTES_WORKSHIFT_QUEUE, true);
    }

    @Bean
    public Binding bindingWorkshiftEvents(Queue reportesWorkshiftQueue, TopicExchange workshiftExchange) {
        return BindingBuilder.bind(reportesWorkshiftQueue).to(workshiftExchange).with("workshift.#");
    }
}
