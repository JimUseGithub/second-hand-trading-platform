package com.zxj.common.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JacksonLongAsStringConfigTest {

    static class Demo {
        public Long id;
        public long longId;
        public int intVal;
    }

    @Test
    void shouldSerializeLongAsJsonString() throws Exception {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();

        JacksonLongAsStringConfig config = new JacksonLongAsStringConfig();
        config.longAsStringCustomizer().customize(builder);

        ObjectMapper mapper = builder.build();
        Demo d = new Demo();
        d.id = 2035745212548018177L;
        d.longId = 2035745212548018200L;
        d.intVal = 42;

        String json = mapper.writeValueAsString(d);

        // id/longId 必须带引号（字符串），而 intVal 仍为 number
        assertTrue(json.contains("\"id\":\"2035745212548018177\""));
        assertTrue(json.contains("\"longId\":\"2035745212548018200\""));
        assertTrue(json.contains("\"intVal\":42"));
    }
}

