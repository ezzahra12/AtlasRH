package com.atlasrh.service;

import com.atlasrh.dto.AncienneteResponseDto;
import com.atlasrh.dto.EmployeResponseDto;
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



}
