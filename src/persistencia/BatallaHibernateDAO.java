package persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.List;
import modelo.HistorialBatalla;

public class BatallaHibernateDAO {

    private static final EntityManagerFactory emf
            = Persistence.createEntityManagerFactory("ArenaPOOPersistenceUnit");

    public void registrarBatalla(HistorialBatalla batalla) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(batalla);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    public List<HistorialBatalla> obtenerHistorial() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT h FROM HistorialBatalla h ORDER BY h.fechaRegistro DESC",
                    HistorialBatalla.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}
