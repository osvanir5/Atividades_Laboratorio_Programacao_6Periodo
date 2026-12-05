package jpa;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Utilitário Singleton para o EntityManagerFactory do JPA/Hibernate.
 * O EMF é caro de criar e deve existir apenas uma vez na aplicação.
 * O EntityManager, por outro lado, é leve e deve ser aberto e fechado
 * a cada unidade de trabalho (transação).
 */
public final class JPAUtil {

    private static final String PERSISTENCE_UNIT = "BibliotecaPU";
    private static volatile EntityManagerFactory emf;

    private JPAUtil() {
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            synchronized (JPAUtil.class) {
                if (emf == null) {
                    emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
                    System.out.println("[JPAUtil] EntityManagerFactory criado (unidade: " + PERSISTENCE_UNIT + ").");
                }
            }
        }
        return emf;
    }

    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /** Fecha o EMF ao encerrar a aplicação (opcional, mas recomendado). */
    public static void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            System.out.println("[JPAUtil] EntityManagerFactory fechado.");
        }
    }
}
