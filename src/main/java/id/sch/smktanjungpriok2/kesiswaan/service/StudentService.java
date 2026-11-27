package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.AcademicYearDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AcademicYear;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;

import java.util.List;

public class StudentService {

    private final StudentDao studentDao;
    private final AcademicYearDao academicYearDao;

    public StudentService() {
        this.studentDao = new StudentDao();
        this.academicYearDao = new AcademicYearDao();
    }

    public List<Student> searchStudents(String keyword, Integer classId, String status) {
        return studentDao.search(keyword, classId, status);
    }

    public Student getStudentById(int id) {
        return studentDao.findById(id);
    }

    public boolean saveStudent(Student student) {
        if (student.getNis() == null || student.getNis().isBlank()) {
            throw new IllegalArgumentException("Nomor Induk Siswa (NIS) wajib diisi.");
        }
        if (student.getFullName() == null || student.getFullName().isBlank()) {
            throw new IllegalArgumentException("Nama lengkap siswa wajib diisi.");
        }
        if (student.getGender() == null || (!student.getGender().equals("L") && !student.getGender().equals("P"))) {
            throw new IllegalArgumentException("Jenis kelamin harus dipilih (L/P).");
        }

        // Cek keunikan NIS
        Student existing = studentDao.findByNis(student.getNis());
        if (existing != null && existing.getId() != student.getId()) {
            throw new IllegalArgumentException("NIS " + student.getNis() + " sudah terdaftar di sistem.");
        }

        AcademicYear activeYear = academicYearDao.findActive();
        int activeYearId = activeYear != null ? activeYear.getId() : 1;

        if (student.getId() > 0) {
            return studentDao.update(student, activeYearId);
        } else {
            return studentDao.create(student, activeYearId);
        }
    }

    public boolean deleteStudent(int id) {
        return studentDao.delete(id);
    }
}
