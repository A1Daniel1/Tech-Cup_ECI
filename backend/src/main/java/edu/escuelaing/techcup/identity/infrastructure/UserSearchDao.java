package edu.escuelaing.techcup.identity.infrastructure;

import edu.escuelaing.techcup.identity.domain.AppUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ad-hoc native queries backing the admin console's global user search.
 *
 * <p>Kept outside {@link AppUserRepository} because the console needs to combine
 * several optional filters at runtime instead of a fixed derived query.</p>
 */
@Repository
public class UserSearchDao {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Free-text search across the user directory for the admin console.
     *
     * <p>The search term travels as a bound parameter; it is never concatenated into
     * the SQL text, so a crafted value cannot alter the statement's structure.</p>
     */
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<AppUser> searchByAnyField(String term) {
        String sql = "SELECT * FROM users"
                + " WHERE LOWER(full_name) LIKE LOWER(:term)"
                + " OR LOWER(email) LIKE LOWER(:term)"
                + " ORDER BY full_name ASC";
        return entityManager.createNativeQuery(sql, AppUser.class)
                .setParameter("term", "%" + term + "%")
                .getResultList();
    }
}
