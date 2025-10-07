package com.emobile.springtodo.repository.impl;

import com.emobile.springtodo.entity.ToDo;
import com.emobile.springtodo.repository.ToDoRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional
public class HibernateToDoRepositoryImpl implements ToDoRepository {

    private final SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public ToDo save(ToDo todo) {
        if (todo.getId() == null) {
            todo.setId(UUID.randomUUID());
        }
        getSession().persist(todo);
        return todo;
    }

    @Override
    public Optional<ToDo> findById(UUID id) {
        return Optional.ofNullable(getSession().get(ToDo.class, id));
    }

    @Override
    public ToDo update(ToDo todo, UUID id) {
        ToDo existing = getSession().get(ToDo.class, id);
        if (existing == null) {
            throw new RuntimeException("ToDo not found with id " + id);
        }
        existing.setDescription(todo.getDescription());
        existing.setExpirationDate(todo.getExpirationDate());
        existing.setDone(todo.isDone());
        getSession().merge(existing);
        return existing;
    }

    @Override
    public void delete(UUID id) {
        ToDo todo = getSession().get(ToDo.class, id);
        if (todo != null) {
            getSession().remove(todo);
        }
    }

    @Override
    public List<ToDo> findAll(int limit, int offset) {
        return getSession().createQuery("FROM ToDo ORDER BY id", ToDo.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .list();
    }

    @Override
    public int countByDone(boolean done) {
        Long count = getSession().createQuery(
                        "SELECT COUNT(t) FROM ToDo t WHERE t.done = :done", Long.class)
                .setParameter("done", done)
                .uniqueResult();
        return count.intValue();
    }

    @Override
    public int countAll() {
        Long count = getSession().createQuery("SELECT COUNT(t) FROM ToDo t", Long.class)
                .uniqueResult();
        return count.intValue();
    }

    @Override
    public void deleteAll() {
        getSession().createMutationQuery("DELETE FROM ToDo").executeUpdate();
    }
}
