package dev.eliascosta.invoice.sampleintegrity;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * Stand-in for a real service used by the data integrity integration test (D-086): it lives in its
 * own base package and does <em>not</em> scan {@code common}, so the error handling comes from the
 * auto-configuration alone, as in the services. Kept apart from {@code sampleservice} and {@code
 * samplemessaging} because its entity maps {@code sample_items}, a table only this test creates.
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan
public class SampleIntegrityApplication {}
