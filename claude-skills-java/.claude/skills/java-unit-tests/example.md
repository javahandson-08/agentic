# Example: the expected test style

A short test for a `StudentService` that is not part of this project. Copy the style, not the class.

```java
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    @Test
    @DisplayName("enrol saves the student when the course has free seats")
    void enrol_whenSeatsAvailable_shouldSaveStudent() {
        Student student = new Student("STU-7", "Meera Iyer", 0);
        when(repository.findById("STU-7")).thenReturn(Optional.of(student));
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student enrolled = service.enrol("STU-7", "JAVA-101");

        assertThat(enrolled.courses()).isEqualTo(1);
        verify(repository).save(any(Student.class));
    }

    @Test
    @DisplayName("enrol throws and saves nothing when the student does not exist")
    void enrol_whenStudentMissing_shouldThrow() {
        when(repository.findById("STU-404")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enrol("STU-404", "JAVA-101"))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("No student STU-404");
        verify(repository, never()).save(any());
    }
}
```
