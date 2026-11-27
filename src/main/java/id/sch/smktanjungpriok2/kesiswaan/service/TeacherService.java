package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;

import java.util.List;

public class TeacherService {

    private final TeacherDao teacherDao;

    public TeacherService() {
        this.teacherDao = new TeacherDao();
    }

    public List<Teacher> getAllTeachers() {
        return teacherDao.findAll();
    }

    public Teacher getTeacherById(int id) {
        return teacherDao.findById(id);
    }

    public boolean saveTeacher(Teacher teacher) {
        if (teacher.getFullName() == null || teacher.getFullName().isBlank()) {
            throw new IllegalArgumentException("Nama lengkap guru tidak boleh kosong.");
        }
        if (teacher.getGender() == null || (!teacher.getGender().equals("L") && !teacher.getGender().equals("P"))) {
            throw new IllegalArgumentException("Jenis kelamin harus dipilih (L/P).");
        }

        // Cek keunikan NIP jika diisi
        if (teacher.getNip() != null && !teacher.getNip().isBlank()) {
            Teacher existing = teacherDao.findByNip(teacher.getNip());
            if (existing != null && existing.getId() != teacher.getId()) {
                throw new IllegalArgumentException("NIP " + teacher.getNip() + " sudah digunakan oleh guru lain.");
            }
        }

        if (teacher.getId() > 0) {
            return teacherDao.update(teacher);
        } else {
            return teacherDao.create(teacher);
        }
    }

    public boolean deleteTeacher(int id) {
        return teacherDao.delete(id);
    }
}
