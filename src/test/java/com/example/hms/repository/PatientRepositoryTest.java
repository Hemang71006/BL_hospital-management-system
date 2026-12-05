package com.example.hms.repository;

import com.example.hms.entity.Patient;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Project Name : Hospital Management System
 * Module       : Patient Repository
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests database operations provided by PatientRepository.
 * Verifies saving, retrieving, listing, updating and deleting
 * patient records against the test database.
 */

@SpringBootTest
@Transactional
class PatientRepositoryTest {

    @Autowired
    private PatientRepository patientRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // Test whether a patient can be saved successfully
    @Test
    void shouldSavePatient() {

        Patient savedPatient = patientRepository.save(createPatient());

        // The generated identifier proves the insert succeeded
        assertThat(savedPatient.getId()).isNotNull();
        assertThat(savedPatient.getName()).isEqualTo("Test Patient");
        assertThat(savedPatient.getAge()).isEqualTo(35);
    }

    // Test whether a patient can be retrieved using patient ID
    @Test
    void shouldFindPatientById() {

        Patient patient = patientRepository.saveAndFlush(createPatient());
        Long patientId = patient.getId();

        // Clear the persistence context to force a database read
        entityManager.clear();

        Optional<Patient> result = patientRepository.findById(patientId);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Test Patient");
        assertThat(result.get().getDisease()).isEqualTo("Fever");
    }

    // Test whether patient details can be updated
    @Test
    void shouldUpdatePatient() {

        Patient patient = patientRepository.saveAndFlush(createPatient());
        Long patientId = patient.getId();

        entityManager.clear();

        Patient existingPatient = patientRepository.findById(patientId)
                .orElseThrow();

        existingPatient.setName("Updated Patient");
        existingPatient.setAge(40);

        patientRepository.saveAndFlush(existingPatient);
        entityManager.clear();

        Patient updatedPatient = patientRepository.findById(patientId)
                .orElseThrow();

        assertThat(updatedPatient.getName()).isEqualTo("Updated Patient");
        assertThat(updatedPatient.getAge()).isEqualTo(40);
    }

    // Test whether a patient can be deleted using patient ID
    @Test
    void shouldDeletePatient() {

        Patient patient = patientRepository.saveAndFlush(createPatient());
        Long patientId = patient.getId();

        patientRepository.deleteById(patientId);
        patientRepository.flush();

        assertThat(patientRepository.findById(patientId)).isEmpty();
    }

    // Test whether all saved patients are returned
    @Test
    void shouldFindAllPatients() {

        patientRepository.save(createPatient());
        patientRepository.save(Patient.builder()
                .name("Second Patient")
                .age(40)
                .gender("Female")
                .disease("Cold")
                .address("Mumbai")
                .phoneNumber("9876543211")
                .build());

        List<Patient> patients = patientRepository.findAll();

        assertThat(patients).hasSize(2);
        assertThat(patients)
                .extracting(Patient::getName)
                .containsExactlyInAnyOrder("Test Patient", "Second Patient");
    }

    // Test whether searching for a missing patient returns empty
    @Test
    void shouldReturnEmptyWhenPatientDoesNotExist() {

        assertThat(patientRepository.findById(9999L)).isEmpty();
    }

    // Create a reusable sample patient for testing
    private Patient createPatient() {

        return Patient.builder()
                .name("Test Patient")
                .age(35)
                .gender("Male")
                .disease("Fever")
                .address("Chennai")
                .phoneNumber("9876543210")
                .build();
    }
}
