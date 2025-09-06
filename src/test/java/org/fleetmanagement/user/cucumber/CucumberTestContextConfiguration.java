package org.fleetmanagement.user.cucumber;

import io.cucumber.spring.CucumberContextConfiguration;
import org.fleetmanagement.user.IntegrationTest;
import org.springframework.test.context.web.WebAppConfiguration;

@CucumberContextConfiguration
@IntegrationTest
@WebAppConfiguration
public class CucumberTestContextConfiguration {}
