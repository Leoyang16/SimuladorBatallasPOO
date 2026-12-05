package modelo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import persistencia.PersonajeDAO;

public class GestorArenaModelo {

    private final List<PersonajeBase> roster = new ArrayList<>();
    private final PersonajeDAO personajeDAO = new PersonajeDAO();

    public GestorArenaModelo() throws SQLException {
        // Carga inicial desde MySQL al abrir la aplicación
        roster.addAll(personajeDAO.listarTodos());
    }

    public void agregar(PersonajeBase nuevo) throws SQLException {
        if (nuevo == null) {
            throw new IllegalArgumentException("El personaje no puede ser nulo.");
        }
        if (buscarPorId(nuevo.getId()) != null) {
            throw new IllegalArgumentException("Ya existe un combatiente registrado con el ID: " + nuevo.getId());
        }
        personajeDAO.insertar(nuevo);
        roster.add(nuevo);
    }

    public List<PersonajeBase> obtenerTodos() {
        return new ArrayList<>(roster);
    }

    public PersonajeBase buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        for (PersonajeBase p : roster) {
            if (p.getId().equalsIgnoreCase(id.trim())) {
                return p;
            }
        }
        return null;
    }

    public boolean actualizar(PersonajeBase actualizado) throws SQLException {
        if (actualizado == null) {
            return false;
        }
        for (int i = 0; i < roster.size(); i++) {
            if (roster.get(i).getId().equalsIgnoreCase(actualizado.getId())) {
                if (personajeDAO.actualizar(actualizado)) {
                    roster.set(i, actualizado);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean eliminar(String id) throws SQLException {
        if (id == null) {
            return false;
        }
        if (personajeDAO.eliminar(id.trim())) {
            return roster.removeIf(p -> p.getId().equalsIgnoreCase(id.trim()));
        }
        return false;
    }
}
