package dao;

import jpa.JPAUtil;
import model.Emprestimo;
import model.Livro;
import model.Usuario;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * DAO JPA para o módulo de empréstimos.
 * Controla registro, devolução e consulta, atualizando a quantidade disponível do livro.
 */
public class EmprestimoDAO {

    /**
     * Registra um novo empréstimo.
     * Decrementa a quantidade disponível do livro.
     */
    public void registrar(Emprestimo emprestimo) {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Livro livro = em.find(Livro.class, emprestimo.getLivro().getId());
            if (livro == null) {
                throw new DAOException("Livro não encontrado para empréstimo.");
            }
            if (livro.getQuantidade() <= 0) {
                throw new DAOException("Não há exemplares disponíveis deste livro.");
            }

            Usuario usuario = em.find(Usuario.class, emprestimo.getUsuario().getId());
            if (usuario == null) {
                throw new DAOException("Usuário responsável não encontrado.");
            }

            emprestimo.setLivro(livro);
            emprestimo.setUsuario(usuario);
            emprestimo.setSituacao(Emprestimo.Situacao.ATIVO);
            if (emprestimo.getDataEmprestimo() == null) {
                emprestimo.setDataEmprestimo(LocalDate.now());
            }

            livro.setQuantidade(livro.getQuantidade() - 1);
            em.persist(emprestimo);
            em.merge(livro);

            tx.commit();
        } catch (DAOException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new DAOException("Erro ao registrar empréstimo.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Registra a devolução de um empréstimo ativo.
     * Incrementa a quantidade disponível do livro.
     */
    public void registrarDevolucao(int emprestimoId) {
        EntityManager em = JPAUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Emprestimo emp = em.find(Emprestimo.class, emprestimoId);
            if (emp == null) {
                throw new DAOException("Empréstimo não encontrado.");
            }
            if (emp.getSituacao() == Emprestimo.Situacao.DEVOLVIDO) {
                throw new DAOException("Este empréstimo já foi devolvido.");
            }

            emp.setDataEfetivaDevolucao(LocalDate.now());
            emp.setSituacao(Emprestimo.Situacao.DEVOLVIDO);

            Livro livro = emp.getLivro();
            livro.setQuantidade(livro.getQuantidade() + 1);
            em.merge(livro);
            em.merge(emp);

            tx.commit();
        } catch (DAOException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new DAOException("Erro ao registrar devolução.", e);
        } finally {
            em.close();
        }
    }

    public Optional<Emprestimo> buscarPorId(int id) {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            Emprestimo emp = em.find(Emprestimo.class, id);
            if (emp != null) {
                // força carregamento dos relacionamentos enquanto a sessão está aberta
                emp.getLivro().getTitulo();
                emp.getUsuario().getNome();
            }
            return Optional.ofNullable(emp);
        } catch (Exception e) {
            throw new DAOException("Erro ao buscar empréstimo.", e);
        } finally {
            em.close();
        }
    }

    public List<Emprestimo> listarTodos() {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            TypedQuery<Emprestimo> query = em.createQuery(
                    "SELECT e FROM Emprestimo e "
                            + "JOIN FETCH e.livro "
                            + "JOIN FETCH e.usuario "
                            + "ORDER BY e.dataEmprestimo DESC",
                    Emprestimo.class);
            return query.getResultList();
        } catch (Exception e) {
            throw new DAOException("Erro ao listar empréstimos.", e);
        } finally {
            em.close();
        }
    }

    public List<Emprestimo> listarAtivos() {
        EntityManager em = JPAUtil.createEntityManager();
        try {
            TypedQuery<Emprestimo> query = em.createQuery(
                    "SELECT e FROM Emprestimo e "
                            + "JOIN FETCH e.livro "
                            + "JOIN FETCH e.usuario "
                            + "WHERE e.situacao = :sit "
                            + "ORDER BY e.dataPrevistaDevolucao",
                    Emprestimo.class);
            query.setParameter("sit", Emprestimo.Situacao.ATIVO);
            return query.getResultList();
        } catch (Exception e) {
            throw new DAOException("Erro ao listar empréstimos ativos.", e);
        } finally {
            em.close();
        }
    }
}
