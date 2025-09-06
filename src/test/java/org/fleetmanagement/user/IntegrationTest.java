package org.fleetmanagement.user;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.fleetmanagement.user.config.AsyncSyncConfiguration;
import org.fleetmanagement.user.config.EmbeddedElasticsearch;
import org.fleetmanagement.user.config.EmbeddedKafka;
import org.fleetmanagement.user.config.EmbeddedRedis;
import org.fleetmanagement.user.config.EmbeddedSQL;
import org.fleetmanagement.user.config.JacksonConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(classes = { UserServiceApp.class, JacksonConfiguration.class, AsyncSyncConfiguration.class })
@EmbeddedRedis
@EmbeddedElasticsearch
@EmbeddedSQL
@EmbeddedKafka
public @interface IntegrationTest {
}
