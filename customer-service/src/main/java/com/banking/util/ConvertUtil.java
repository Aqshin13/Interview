package com.banking.util;

import com.banking.dto.event.Event;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import tools.jackson.databind.ObjectMapper;

public class ConvertUtil {



    public static Event convertToEvent(ConsumerRecord<String, String> record){
        ObjectMapper objectMapper=new ObjectMapper();
        String strEvent = objectMapper.readValue(record.value(), String.class);
        return objectMapper.readValue(strEvent,Event.class);
    }


}
