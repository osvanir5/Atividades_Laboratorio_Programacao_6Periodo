package dao;

import jpa.JPAUtil;
import model.Livro;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

/**
 * Implementação JPA/Hibernate do acesso a dados de Livro.
 * Utiliza EntityManager, transações e JPQL.
 * O ciclo de vida do EntityManager é respeitado: aberto, usado em uma
 * transação e fechado a cada operação.
 */
public class LivroDAOJPA implements ILivroDAO {

    @Override
    public void inserir(Livro livro) {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(livro);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new DAOException("Erro ao cadastrar o livro (JPA).", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Livro> listarTodos() {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            TypedQuery<Livro> query = em.createQuery(
                    "SELECT l FROM Livro l ORDER BY l.titulo", Livro.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new DAOException("Erro ao listar os livros (JPA).", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Livro> buscarPorId(int id) {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            Livro livro = em.find(Livro.class, id);
            return Optional.ofNullable(livro);
        } catch (Exception e) {
            throw new DAOException("Erro ao consultar o livro pelo ID (JPA).", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Livro> pesquisarPorTituloOuAutor(String termo) {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            TypedQuery<Livro> query = em.createQuery(
                    "SELECT l FROM Livro l WHERE LOWER(l.titulo) LIKE LOWER(:termo) "
                            + "OR LOWER(l.autor) LIKE LOWER(:termo) ORDER BY l.titulo",
                    Livro.class);
            query.setParameter("termo", "%" + termo + "%");
            return query.getResultList();
        } catch (Exception e) {
            throw new DAOException("Erro ao pesquisar livros (JPA).", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean atualizar(Livro livro) {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(livro);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new DAOException("Erro ao atualizar o livro (JPA).", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean excluir(int id) {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Livro livro = em.find(Livro.class, id);
            if (livro == null) {
                tx.rollback();
                return false;
            }
            em.remove(livro);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new DAOException("Erro ao excluir o livro (JPA).", e);
        } finally {
            em.close();
        }
    }

    @Override
    public boolean isbnEmUso(String isbn, int idIgnorado) {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(l) FROM Livro l WHERE l.isbn = :isbn AND l.id <> :id",
                    Long.class);
            query.setParameter("isbn", isbn);
            query.setParameter("id", idIgnorado);
            return query.getSingleResult() > 0;
        } catch (Exception e) {
            throw new DAOException("Erro ao verificar o ISBN (JPA).", e);
        } finally {
            em.close();
        }
    }
}
