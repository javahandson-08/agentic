package com.javahandson.employees;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    private static Employee active(String id, String name, String department, String salary) {
        return new Employee(id, name, department, new BigDecimal(salary), true);
    }

    private static Employee inactive(String id, String name, String department, String salary) {
        return new Employee(id, name, department, new BigDecimal(salary), false);
    }

    private void stubSaveReturnsArgument() {
        when(repository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // ---------- findById ----------

    @Test
    @DisplayName("findById returns the employee when it exists")
    void findById_whenEmployeeExists_shouldReturnEmployee() {
        Employee employee = active("EMP-1", "Asha Rao", "Engineering", "50000.00");
        when(repository.findById("EMP-1")).thenReturn(Optional.of(employee));

        Employee found = service.findById("EMP-1");

        assertThat(found).isEqualTo(employee);
    }

    @Test
    @DisplayName("findById throws EmployeeNotFoundException when the employee does not exist")
    void findById_whenEmployeeMissing_shouldThrow() {
        when(repository.findById("EMP-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("EMP-404"))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("No employee EMP-404");
    }

    // ---------- giveRaise ----------

    @Test
    @DisplayName("giveRaise increases the salary by the given percent and saves the employee")
    void giveRaise_whenValidPercent_shouldSaveRaisedSalary() {
        when(repository.findById("EMP-1"))
                .thenReturn(Optional.of(active("EMP-1", "Asha Rao", "Engineering", "50000.00")));
        stubSaveReturnsArgument();

        Employee raised = service.giveRaise("EMP-1", 10);

        assertThat(raised.salary()).isEqualByComparingTo("55000.00");
        assertThat(raised.id()).isEqualTo("EMP-1");
        assertThat(raised.active()).isTrue();
        verify(repository).save(any(Employee.class));
    }

    @Test
    @DisplayName("giveRaise rounds the new salary to two decimals using HALF_UP")
    void giveRaise_whenResultHasMoreThanTwoDecimals_shouldRoundHalfUp() {
        when(repository.findById("EMP-1"))
                .thenReturn(Optional.of(active("EMP-1", "Asha Rao", "Engineering", "0.10")));
        stubSaveReturnsArgument();

        Employee raised = service.giveRaise("EMP-1", 5);

        // 0.10 * 1.05 = 0.105 -> 0.11 with HALF_UP
        assertThat(raised.salary()).isEqualByComparingTo("0.11");
        assertThat(raised.salary().scale()).isEqualTo(2);
    }

    @Test
    @DisplayName("giveRaise accepts the lowest valid raise of 1 percent")
    void giveRaise_whenPercentIsOne_shouldSaveRaisedSalary() {
        when(repository.findById("EMP-1"))
                .thenReturn(Optional.of(active("EMP-1", "Asha Rao", "Engineering", "50000.00")));
        stubSaveReturnsArgument();

        Employee raised = service.giveRaise("EMP-1", 1);

        assertThat(raised.salary()).isEqualByComparingTo("50500.00");
        verify(repository).save(any(Employee.class));
    }

    @Test
    @DisplayName("giveRaise accepts the highest valid raise of 20 percent")
    void giveRaise_whenPercentIsMax_shouldSaveRaisedSalary() {
        when(repository.findById("EMP-1"))
                .thenReturn(Optional.of(active("EMP-1", "Asha Rao", "Engineering", "50000.00")));
        stubSaveReturnsArgument();

        Employee raised = service.giveRaise("EMP-1", 20);

        assertThat(raised.salary()).isEqualByComparingTo("60000.00");
        verify(repository).save(any(Employee.class));
    }

    @Test
    @DisplayName("giveRaise throws and saves nothing when the raise is 0 percent")
    void giveRaise_whenPercentIsZero_shouldThrow() {
        assertThatThrownBy(() -> service.giveRaise("EMP-1", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Raise must be between 1 and 20 percent");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("giveRaise throws and saves nothing when the raise is above 20 percent")
    void giveRaise_whenPercentAboveMax_shouldThrow() {
        assertThatThrownBy(() -> service.giveRaise("EMP-1", 21))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Raise must be between 1 and 20 percent");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("giveRaise checks the percent before looking up the employee")
    void giveRaise_whenPercentInvalid_shouldNotLookUpEmployee() {
        assertThatThrownBy(() -> service.giveRaise("EMP-1", -5))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).findById(any());
    }

    @Test
    @DisplayName("giveRaise throws and saves nothing when the employee does not exist")
    void giveRaise_whenEmployeeMissing_shouldThrow() {
        when(repository.findById("EMP-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.giveRaise("EMP-404", 10))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("No employee EMP-404");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("giveRaise throws and saves nothing when the employee is not active")
    void giveRaise_whenEmployeeInactive_shouldThrow() {
        when(repository.findById("EMP-2"))
                .thenReturn(Optional.of(inactive("EMP-2", "Ravi Kumar", "Sales", "40000.00")));

        assertThatThrownBy(() -> service.giveRaise("EMP-2", 10))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Employee EMP-2 is not active");
        verify(repository, never()).save(any());
    }

    // ---------- activeInDepartment ----------

    @Test
    @DisplayName("activeInDepartment returns only active employees of the department, sorted by name")
    void activeInDepartment_whenMixedEmployees_shouldReturnActiveSortedByName() {
        Employee zara = active("EMP-1", "Zara Khan", "Engineering", "70000.00");
        Employee arjun = active("EMP-2", "Arjun Mehta", "Engineering", "65000.00");
        Employee retired = inactive("EMP-3", "Bela Shah", "Engineering", "60000.00");
        Employee sales = active("EMP-4", "Chirag Patel", "Sales", "45000.00");
        when(repository.findAll()).thenReturn(List.of(zara, arjun, retired, sales));

        List<Employee> result = service.activeInDepartment("Engineering");

        assertThat(result).containsExactly(arjun, zara);
    }

    @Test
    @DisplayName("activeInDepartment matches the department name ignoring case")
    void activeInDepartment_whenDepartmentCaseDiffers_shouldStillMatch() {
        Employee asha = active("EMP-1", "Asha Rao", "Engineering", "50000.00");
        when(repository.findAll()).thenReturn(List.of(asha));

        List<Employee> result = service.activeInDepartment("eNgInEeRiNg");

        assertThat(result).containsExactly(asha);
    }

    @Test
    @DisplayName("activeInDepartment returns an empty list when no active employee is in the department")
    void activeInDepartment_whenNoMatch_shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of(
                inactive("EMP-1", "Asha Rao", "Engineering", "50000.00"),
                active("EMP-2", "Ravi Kumar", "Sales", "40000.00")));

        List<Employee> result = service.activeInDepartment("Engineering");

        assertThat(result).isEmpty();
    }
}
