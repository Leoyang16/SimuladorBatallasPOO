package modelo;

import java.util.ArrayList;
import java.util.List;

public class GestorArenaModelo {

    private final List<PersonajeBase> roster = new ArrayList<>();

    // CREATE: Valida que no haya IDs repetidos antes de agregar
    public void agregar(PersonajeBase nuevo) throws IllegalArgumentException {
        if (nuevo == null) {
            throw new IllegalArgumentException("El personaje no puede ser nulo.");
        }
        if (buscarPorId(nuevo.getId()) != null) {
            throw new IllegalArgumentException("Ya existe un combatiente registrado con el ID: " + nuevo.getId());
        }
        // En Unidad V aquí invocarás primero: personajeDAO.insertar(nuevo);
        roster.add(nuevo);
    }

    // READ: Devuelve copia defensiva de la lista para poblar la JTable y los JComboBox
    public List<PersonajeBase> obtenerTodos() {
        return new ArrayList<>(roster);
    }

    // READ (Individual): Busca un personaje específico por su ID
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

    // UPDATE: Reemplaza los datos del personaje que coincida con el ID
    public boolean actualizar(PersonajeBase actualizado) {
        if (actualizado == null) {
            return false;
        }
        for (int i = 0; i < roster.size(); i++) {
            if (roster.get(i).getId().equalsIgnoreCase(actualizado.getId())) {
                // En Unidad V aquí invocarás primero: personajeDAO.actualizar(actualizado);
                roster.set(i, actualizado);
                return true;
            }
        }
        return false;
    }

    // DELETE: Elimina usando removeIf() comparando el ID
    public boolean eliminar(String id) {
        if (id == null) {
            return false;
        }
        // En Unidad V aquí invocarás primero: personajeDAO.eliminar(id);
        return roster.removeIf(p -> p.getId().equalsIgnoreCase(id.trim()));
    }
}