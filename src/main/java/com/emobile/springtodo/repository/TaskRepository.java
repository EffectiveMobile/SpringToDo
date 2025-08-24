package com.emobile.springtodo.repository;

import com.emobile.springtodo.entity.Tasks;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class TaskRepository {

    private final SessionFactory sessionFactory;

    public TaskRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    public int countCompleted() {
        String hql = "SELECT COUNT(*) FROM Tasks WHERE completed = true";
        Query<Long> query = getCurrentSession().createQuery(hql, Long.class);
        return query.uniqueResult().intValue();
    }

    public List<Tasks> findAll(int limit, int offset) {
        String hql = "FROM Tasks ORDER BY createdAt DESC";
        Query<Tasks> query = getCurrentSession().createQuery(hql, Tasks.class);
        query.setMaxResults(limit);
        query.setFirstResult(offset);
        return query.getResultList();
    }

    public Optional<Tasks> findById(Long id) {
        Tasks task = getCurrentSession().get(Tasks.class, id);
        return Optional.ofNullable(task);
    }

    public Long save(Tasks task) {
        return (Long) getCurrentSession().save(task);
    }

    public void update(Tasks task) {
        getCurrentSession().merge(task);
    }

    public void delete(Long id) {
        Tasks task = getCurrentSession().get(Tasks.class, id);
        if (task != null) {
            getCurrentSession().delete(task);
        }
    }
}