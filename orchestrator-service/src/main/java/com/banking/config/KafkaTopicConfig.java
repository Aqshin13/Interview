package com.banking.config;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {


    @Bean
    public NewTopic createTopUpTopic(){
        return TopicBuilder.name("topup-created-topic")
                .build();
    }

    @Bean
    public NewTopic topUpProcessingTopic(){
        return TopicBuilder.name("topup-processing-topic")
                .build();
    }

    @Bean
    public NewTopic topUpResultTopic(){
        return TopicBuilder.name("top-up-result-topic")
                .build();
    }

    @Bean
    public NewTopic topUpResultProcessingTopic(){
        return TopicBuilder.name("topup-result-processing-topic")
                .build();
    }

    @Bean
    public NewTopic topUpResultFinishTopic(){
        return TopicBuilder.name("top-up-finish-topic")
                .build();
    }
//------------------------------------------------------------------------


    @Bean
    public NewTopic createPurchaseTopic(){
        return TopicBuilder.name("purchase-created-topic")
                .build();
    }

    @Bean
    public NewTopic purchaseProcessingTopic(){
        return TopicBuilder.name("purchase-processing-topic")
                .build();
    }

    @Bean
    public NewTopic purchaseResultTopic(){
        return TopicBuilder.name("purchase-result-topic")
                .build();
    }

    @Bean
    public NewTopic purchaseResultProcessingTopic(){
        return TopicBuilder.name("purchase-result-processing-topic")
                .build();
    }

    @Bean
    public NewTopic purchaseFinishTopic(){
        return TopicBuilder.name("purchase-finish-topic")
                .build();
    }


//    ---------------------------------------------------------------------




    @Bean
    public NewTopic createRefundTopic(){
        return TopicBuilder.name("refund-created-topic").build();
    }


    @Bean
    public NewTopic refundProcessingTopic(){
        return TopicBuilder.name("refund-processing-topic").build();
    }


    @Bean
    public NewTopic failedRefundTopic(){
        return TopicBuilder.name("refund-failed-topic").build();
    }


    @Bean
    public NewTopic successRefundTopic(){
        return TopicBuilder.name("refund-success-topic").build();
    }


    @Bean
    public NewTopic cancelRefundTopic(){
        return TopicBuilder.name("refund-cancel-topic").build();
    }
}
