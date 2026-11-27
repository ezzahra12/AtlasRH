package com.atlasrh.service;

import com.atlasrh.dto.AncienneteResponseDto;
import com.atlasrh.dto.EmployeResponseDto;
import com.atlasrh.dto.EmployeRequestDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.model.Departement;
import com.atlasrh.model.Employe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import com.atlasrh.repository.EmployeRepository;
import org.mockito.Mock;
import com.atlasrh.repository.DepartementRepository;

import org.mockito.InjectMocks;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
@ExtendWith(MockitoExtension.class )
public class EmployeServiceTest {
    @Mock
    private EmployeRepository employeRepository;
    @Mock
    private DepartementRepository departementRepository;
    @InjectMocks
    private  EmployeService employeService;
     @Test
     void shouldReturnAllEmployes(){
     //  Arrange
         List<Employe> employes= new ArrayList<>();
         Employe emp1=new Employe();
         Employe emp2=new Employe();
         employes.add(emp1);
         employes.add(emp2);
         when(employeRepository.findAll()).thenReturn(employes);
     //Act
         List<EmployeResponseDto> result=employeService.getAllEmployes();
         //assert
         assertEquals(2, result.size());
         System.out.println(result.size());
     }
     @Test
     public void shouldReturnEmptyListWhenNoEmployeExist(){
          List<Employe> employes=new ArrayList<>();
          when(employeRepository.findAll()).thenReturn(employes);
          List<EmployeResponseDto> result=employeService.getAllEmployes();
          assertEquals(0,result.size());
         System.out.println(result.size());

     }
     @Test
     public void shouldGetEmployesById(){
         //Arrange
         Long id= 1L;
         Employe employe=new Employe();
         employe.setId(id);
         when(employeRepository.findById(id)).thenReturn(Optional.of(employe));
         //Act
         EmployeResponseDto result=employeService.getEmployeById(id);
         //Assert
         assertEquals(id, result.getId());

     }

     @Test
     public void shouldCalculateAncienneteInYearsAndMonths(){
         //Arrange
         Long id= 1L;
         Employe employe=new Employe();
         employe.setId(id);
         employe.setDateEmbauche(LocalDate.now().minusMonths(26));
         when(employeRepository.findById(id)).thenReturn(Optional.of(employe));
         //Act
         AncienneteResponseDto result=employeService.getAnciennete(id);
         //Assert
         assertEquals(2, result.getAnnees().intValue());
         assertEquals(2, result.getMois().intValue());
         assertEquals(employe.getDateEmbauche(), result.getDateEmbauche());
     }

     @Test
     public void shouldCalculateAncienneteLessThanOneYear(){
         //Arrange
         Long id= 1L;
         Employe employe=new Employe();
         employe.setId(id);
         employe.setDateEmbauche(LocalDate.now().minusMonths(5));
         when(employeRepository.findById(id)).thenReturn(Optional.of(employe));
         //Act
         AncienneteResponseDto result=employeService.getAnciennete(id);
         //Assert
         assertEquals(0, result.getAnnees().intValue());
         assertEquals(5, result.getMois().intValue());
     }

     @Test
     public void shouldFailAncienneteWhenNoHireDate(){
         //Arrange
         Long id= 1L;
         Employe employe=new Employe();
         employe.setId(id);
         when(employeRepository.findById(id)).thenReturn(Optional.of(employe));
         //Act + Assert
         RuntimeException erreur=assertThrows(RuntimeException.class,
                 () -> employeService.getAnciennete(id));
         assertEquals("Cet employé n'a pas de date d'embauche.", erreur.getMessage());
     }



    @Test
    void createsEmployeeWithUniqueIdentifiersAndExistingManager() {
        // Given
        EmployeRequestDto request = employeeRequest();
        request.setManagerId(9L);
        when(departementRepository.findById(3L)).thenReturn(Optional.of(department()));
        Employe manager = employee(9L);
        manager.setPrenom("Ada");
        manager.setNom("Lovelace");
        when(employeRepository.findById(9L)).thenReturn(Optional.of(manager));
        when(employeRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        // When
        EmployeResponseDto result = employeService.createEmploye(request);

        // Then
        assertThat(result.getMatricule()).isEqualTo("E-7");
        assertThat(result.getEmail()).isEqualTo("sam@example.test");
        assertThat(result.getDepartementId()).isEqualTo(3L);
        assertThat(result.getManagerNomComplet()).isEqualTo("Ada Lovelace");
        verify(employeRepository).findByMatricule("E-7");
        verify(employeRepository).findByEmail("sam@example.test");
        verify(employeRepository).save(any());
    }

    @Test
    void rejectsDuplicateEmployeeNumberOnCreation() {
        // Given
        when(employeRepository.findByMatricule("E-7")).thenReturn(Optional.of(employee(8L)));

        // When / Then
        assertThatThrownBy(() -> employeService.createEmploye(employeeRequest()))
                .isInstanceOf(ConflictException.class).hasMessageContaining("matricule");
        verify(employeRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateEmailOnCreation() {
        // Given
        when(employeRepository.findByEmail("sam@example.test")).thenReturn(Optional.of(employee(8L)));

        // When / Then
        assertThatThrownBy(() -> employeService.createEmploye(employeeRequest()))
                .isInstanceOf(ConflictException.class).hasMessageContaining("email");
        verify(employeRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateEmployeeNumberOnUpdate() {
        // Given
        when(employeRepository.findById(7L)).thenReturn(Optional.of(employee(7L)));
        when(employeRepository.findByMatricule("E-7")).thenReturn(Optional.of(employee(8L)));

        // When / Then
        assertThatThrownBy(() -> employeService.updateEmploye(7L, employeeRequest()))
                .isInstanceOf(ConflictException.class).hasMessageContaining("matricule");
        verify(employeRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateEmailOnUpdate() {
        // Given
        when(employeRepository.findById(7L)).thenReturn(Optional.of(employee(7L)));
        when(employeRepository.findByEmail("sam@example.test")).thenReturn(Optional.of(employee(8L)));

        // When / Then
        assertThatThrownBy(() -> employeService.updateEmploye(7L, employeeRequest()))
                .isInstanceOf(ConflictException.class).hasMessageContaining("email");
        verify(employeRepository, never()).save(any());
    }

    @Test
    void updatesEmployeeWithoutTreatingOwnIdentifiersAsDuplicates() {
        // Given
        Employe existing = employee(7L);
        existing.setManager(employee(9L));
        when(employeRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(employeRepository.findByMatricule("E-7")).thenReturn(Optional.of(existing));
        when(employeRepository.findByEmail("sam@example.test")).thenReturn(Optional.of(existing));
        when(departementRepository.findById(3L)).thenReturn(Optional.of(department()));
        when(employeRepository.save(existing)).thenReturn(existing);

        // When
        EmployeResponseDto result = employeService.updateEmploye(7L, employeeRequest());

        // Then
        assertThat(result.getId()).isEqualTo(7L);
        assertThat(result.getMatricule()).isEqualTo("E-7");
        assertThat(result.getEmail()).isEqualTo("sam@example.test");
        assertThat(result.getManagerId()).isNull();
        verify(employeRepository).save(existing);
    }

    @Test
    void assignsAnotherEmployeeAsManagerOnUpdate() {
        // Given
        Employe existing = employee(7L);
        EmployeRequestDto request = employeeRequest();
        request.setManagerId(9L);
        when(employeRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(employeRepository.findById(9L)).thenReturn(Optional.of(employee(9L)));
        when(departementRepository.findById(3L)).thenReturn(Optional.of(department()));
        when(employeRepository.save(existing)).thenReturn(existing);

        // When
        EmployeResponseDto result = employeService.updateEmploye(7L, request);

        // Then
        assertThat(result.getManagerId()).isEqualTo(9L);
        assertThat(existing.getManager().getId()).isEqualTo(9L);
        verify(employeRepository).save(existing);
    }

    @Test
    void rejectsEmployeeAsTheirOwnManager() {
        // Given
        EmployeRequestDto request = employeeRequest();
        request.setManagerId(7L);
        when(employeRepository.findById(7L)).thenReturn(Optional.of(employee(7L)));
        when(departementRepository.findById(3L)).thenReturn(Optional.of(department()));

        // When / Then
        assertThatThrownBy(() -> employeService.updateEmploye(7L, request))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("propre manager");
        verify(employeRepository, never()).save(any());
    }

    @Test
    void rejectsCreationWhenDepartmentDoesNotExist() {
        // Given
        when(departementRepository.findById(3L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> employeService.createEmploye(employeeRequest()))
                .isInstanceOf(NotFoundException.class).hasMessageContaining("3");
        verify(employeRepository, never()).save(any());
    }

    private EmployeRequestDto employeeRequest() {
        EmployeRequestDto request = new EmployeRequestDto();
        request.setMatricule("E-7");
        request.setEmail("sam@example.test");
        request.setPrenom("Sam");
        request.setNom("Lee");
        request.setDateEmbauche(LocalDate.of(2024, 1, 15));
        request.setDepartementId(3L);
        return request;
    }

    private Departement department() {
        Departement department = new Departement();
        department.setId(3L);
        return department;
    }

    private Employe employee(long id) {
        Employe employee = new Employe();
        employee.setId(id);
        return employee;
    }
}
