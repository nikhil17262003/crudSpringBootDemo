package com.example.crudSpringBootDemo.Service;

import com.example.crudSpringBootDemo.Entity.Student;
import com.example.crudSpringBootDemo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    //1.End point Listen

    // 2. Business logic

    // 3. interact with DB

    // 4. Respose back to client(postman)


    private StudentRepository studentRepository;

    //constructor injeting dependency that is service class is based on repository
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    //create student
    public Student createStudent(Student studentReq){
        //business logic
        // store to db
        studentReq.setDeleted(false);
        Student studentResp= studentRepository.save(studentReq);
        return  studentResp;
    }

    // get student particular student based on ID
    public Student getStudent(Long id){
        Optional<Student> studentResp= studentRepository.findByIdAndDeletedIsFalse(id);

        if(studentResp.isPresent()){
            return studentResp.get();
        }
        return null;
        }

    // get all student
    public List<Student> getAllStudent(){
        List<Student> studentList = studentRepository.findByDeletedIsFalse();
        return studentList;

    }

    //update student
    public Student updateStudent(Long id, Student studentReq){
        Optional<Student> existingStudent = studentRepository.findByIdAndDeletedIsFalse(id);

        if(existingStudent.isEmpty()) {
        return null;
        }

        Student studentToSave = existingStudent.get();
        studentToSave.setName(studentReq.getName());
        studentToSave.setAge(studentReq.getAge());
        studentToSave.setRollNo(studentReq.getRollNo());
        studentToSave.setMail(studentReq.getMail());
        studentToSave.setSubject(studentReq.getSubject());

        studentToSave.setDeleted(false);
        return studentRepository.save(studentToSave);

    }

    //delete student
    public Boolean  deleteStudent(Long id){
        Boolean isStudent = studentRepository.existsById(id);

        if (!isStudent) return false;

        studentRepository.deleteById(id);

        return true;

    }
    // delete student softly
    public Boolean deleteStudentSoftly(Long id){

        //get record
        Optional<Student> existingStudent =
                studentRepository.findByIdAndDeletedIsFalse(id);

        if(existingStudent.isEmpty()){
            return false;
        }

        Student studentToSave = existingStudent.get();

        studentToSave.setDeleted(true);

        studentRepository.save(studentToSave);

        return true;
    }
}
