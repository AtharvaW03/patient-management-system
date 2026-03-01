package com.pm.patientservice.controller;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.dto.validators.CreatePatientValidationGroup;
import com.pm.patientservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController //tells spring that this PatientController is a REST controller
@RequestMapping("/patients")  //this PatientController will handle all requests starting with "/patients" for example http://localhost:4000/patients
@Tag(name = "Patient", description = "Patient management APIs") //swagger annotation to group APIs

public class PatientController {
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping //tells spring that the below method will handle GET requests to "/patients"
    @Operation(summary = "Get Patients", description = "Get all patients") //swagger annotation to describe the API operation
    public ResponseEntity<List<PatientResponseDTO>> getPatients() {
        List<PatientResponseDTO> patients = patientService.getPatients();
        return ResponseEntity.ok().body(patients);
    }

    //post mapping annotation is used to handle HTTP POST requests for creating new resources
    @PostMapping
    @Operation(summary = "Create Patient", description = "Create a new patient")//swagger annotation to describe the API operation
    //valid annotation ensures that the incoming request body is validated against the constraints defined in PatientRequestDTO
    //tells spring that the below method will handle POST requests to "/patients"
    //request annotation binds the incoming JSON request body to the patientRequestDTO parameter
    public ResponseEntity<PatientResponseDTO> createPatient(@Validated({Default.class, CreatePatientValidationGroup.class}) @RequestBody PatientRequestDTO patientRequestDTO) {
        PatientResponseDTO patientResponseDTO = patientService.createPatient(patientRequestDTO);

        return ResponseEntity.ok().body(patientResponseDTO);
    }

    //put mapping annotation is used to handle HTTP PUT requests for updating existing resources and id is passed as a path variable
    @PutMapping("/{id}")
    @Operation(summary = "Update Patient", description = "Update an existing patient") //swagger annotation to describe the API operation
    public ResponseEntity<PatientResponseDTO> updatePatient(@PathVariable UUID id, @Validated({Default.class}) @RequestBody PatientRequestDTO patientRequestDTO){

        PatientResponseDTO patientResponseDTO = patientService.updatePatient(id, patientRequestDTO);

        return ResponseEntity.ok().body(patientResponseDTO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Patient", description = "Delete an existing patient") //swagger annotation to describe the API operation
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id){
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }
}
