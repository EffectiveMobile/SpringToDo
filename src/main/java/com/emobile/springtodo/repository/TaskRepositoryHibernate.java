package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Task;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class TaskRepositoryHibernate {

    private final SessionFactory sessionFactory;

    @Autowired
    public TaskRepositoryHibernate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Optional<Task> findById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Task task = session.get(Task.class, id);
            return Optional.of(task);
        }
    }

    public List<Task> findAll(Integer limit, Integer offset) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("FROM Task t ORDER BY t.completedAt DESC", Task.class)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .list();
        }
    }

    public Task save(Task task) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.persist(task);
            transaction.commit();
            return task;
        } catch(Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public Task update(Task task) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            session.merge(task);
            transaction.commit();
            return task;
        } catch(Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            Task task = session.get(Task.class, id);
            if(task != null) {
                session.remove(task);
            }
            transaction.commit();
        } catch(Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public int completedCountAllTasks() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("SELECT COUNT(t) FROM Task t WHERE t.completed = true", Integer.class)
                    .getSingleResult();
        }
    }

    public long countAllTasks() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("SELECT COUNT (t) FROM Task t", Long.class)
                    .getSingleResult();
        }
    }

}
