package controlador;

import java.awt.event.*;
import javax.swing.JOptionPane;
import modelo.*;
import validacion.ValidadorPersonaje;
import vista.ArenaBatallaVista;

public class ArenaControlador extends MouseAdapter implements ActionListener {

    private final GestorArenaModelo modelo;
    private final ArenaBatallaVista vista;
    private String rutaAvatarActual = "";
    private int turno = 1;

    public ArenaControlador(GestorArenaModelo modelo, ArenaBatallaVista vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.vista.setControlador(this, this);
        cargarPersonajesDePrueba();
        this.vista.refrescarTabla(modelo.obtenerTodos());
        actualizarTarjetasArena();
    }

    // Datos iniciales para probar la interfaz de inmediato
    private void cargarPersonajesDePrueba() {
        modelo.agregar(new Saiyan("PER-001", "Goku", 300, 80, 90, 25, "Báculo Sagrado", "recursos/goku.png"));
        modelo.agregar(new Golem("PER-002", "Rockt", 350, 60, 40, 45, "Puños de Roca", "recursos/golem.png"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object fuente = e.getSource();

        try {
            if (fuente == vista.getBtnSubirAvatar()) {
                String ruta = vista.abrirSelectorImagen();
                if (ruta != null && ValidadorPersonaje.esImagenValida(ruta)) {
                    this.rutaAvatarActual = ruta;
                }
            } else if (fuente == vista.getBtnGuardar()) {
                PersonajeBase nuevo = construirDesdeFormulario();
                modelo.agregar(nuevo);
                vista.refrescarTabla(modelo.obtenerTodos());
                vista.limpiarFormulario();
                rutaAvatarActual = "";
                JOptionPane.showMessageDialog(vista, "Combatiente registrado exitosamente.");

            } else if (fuente == vista.getBtnActualizar()) {
                PersonajeBase actualizado = construirDesdeFormulario();
                if (modelo.actualizar(actualizado)) {
                    vista.refrescarTabla(modelo.obtenerTodos());
                    vista.limpiarFormulario();
                    rutaAvatarActual = "";
                    JOptionPane.showMessageDialog(vista, "Combatiente actualizado.");
                } else {
                    JOptionPane.showMessageDialog(vista, "No se encontró el ID para actualizar.");
                }

            } else if (fuente == vista.getBtnEliminar()) {
                String id = vista.getTxtId().getText().trim();
                if (id.isEmpty()) {
                    throw new IllegalArgumentException("Selecciona un personaje de la tabla o escribe su ID.");
                }
                if (modelo.eliminar(id)) {
                    vista.refrescarTabla(modelo.obtenerTodos());
                    vista.limpiarFormulario();
                    rutaAvatarActual = "";
                    JOptionPane.showMessageDialog(vista, "Combatiente eliminado.");
                }

            } else if (fuente == vista.getBtnLimpiar()) {
                vista.limpiarFormulario();
                rutaAvatarActual = "";

            } else if (fuente == vista.getCmbCombatiente1() || fuente == vista.getCmbCombatiente2()) {
                actualizarTarjetasArena();

            } else if (fuente == vista.getBtnAtacar1()) {
                ejecutarTurno(true, false);
            } else if (fuente == vista.getBtnEspecial1()) {
                ejecutarTurno(true, true);
            } else if (fuente == vista.getBtnAtacar2()) {
                ejecutarTurno(false, false);
            } else if (fuente == vista.getBtnEspecial2()) {
                ejecutarTurno(false, true);

            } else if (fuente == vista.getBtnReiniciarCombate()) {
                PersonajeBase p1 = (PersonajeBase) vista.getCmbCombatiente1().getSelectedItem();
                PersonajeBase p2 = (PersonajeBase) vista.getCmbCombatiente2().getSelectedItem();
                if (p1 != null) {
                    p1.setVida(p1.getVidaMaxima());
                }
                if (p2 != null) {
                    p2.setVida(p2.getVidaMaxima());
                }
                turno = 1;
                vista.getTxtBitacora().setText("--- COMBATE REINICIADO ---\n");
                actualizarTarjetasArena();

            } else if (fuente == vista.getBtnRegistrarBatallaBD()) {
                JOptionPane.showMessageDialog(vista, "Listo para conectar con Hibernate en la Unidad V.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Error numérico: Verifica que Vida, Fuerza, Poder y Defensa no estén vacíos.",
                    "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Al hacer clic en una fila de la tabla, carga los datos al formulario
    @Override
    public void mouseClicked(MouseEvent e) {
        int fila = vista.getTablaPersonajes().getSelectedRow();
        if (fila >= 0) {
            String id = vista.getTablaPersonajes().getValueAt(fila, 0).toString();
            PersonajeBase p = modelo.buscarPorId(id);
            if (p != null) {
                vista.getTxtId().setText(p.getId());
                vista.getTxtId().setEditable(false);
                vista.getTxtNombre().setText(p.getNombre());
                vista.getTxtVida().setText(String.valueOf(p.getVidaMaxima()));
                vista.getTxtFuerza().setText(String.valueOf(p.getFuerza()));
                vista.getTxtPoder().setText(String.valueOf(p.getPoder()));
                vista.getTxtDefensa().setText(String.valueOf(p.getDefensa()));
                vista.getTxtArma().setText(p.getArma());
                vista.getCmbClase().setSelectedItem(p.getTipoClase());
                this.rutaAvatarActual = p.getRutaImagen();
                vista.mostrarAvatarEnLabel(vista.getLblPreviewAvatar(), this.rutaAvatarActual);
            }
        }
    }

    private PersonajeBase construirDesdeFormulario() {
        String id = vista.getTxtId().getText().trim();
        String nombre = vista.getTxtNombre().getText().trim();
        String arma = vista.getTxtArma().getText().trim();
        int vida = Integer.parseInt(vista.getTxtVida().getText().trim());
        int fuerza = Integer.parseInt(vista.getTxtFuerza().getText().trim());
        int poder = Integer.parseInt(vista.getTxtPoder().getText().trim());
        int defensa = Integer.parseInt(vista.getTxtDefensa().getText().trim());

        ValidadorPersonaje.validarTodo(id, nombre, arma, rutaAvatarActual, vida, fuerza, poder, defensa);
        return crearInstanciaSegunClase(vista.getClaseSeleccionada(), id, nombre, vida, fuerza, poder, defensa, arma);
    }

    private PersonajeBase crearInstanciaSegunClase(String clase, String id, String nombre,
            int vida, int fuerza, int poder, int defensa, String arma) {
        switch (clase) {
            case "Orco":
                return new Orco(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Ninfa":
                return new Ninfa(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Polinene":
                return new Polinene(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Arquero":
                return new Arquero(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Bardo":
                return new Bardo(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Golem":
                return new Golem(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Saiyan":
                return new Saiyan(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Caballero":
                return new Caballero(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Barbaro":
                return new Barbaro(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Stand":
                return new Stand(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            default:
                throw new IllegalArgumentException("Clase no reconocida: " + clase);
        }
    }

    private void ejecutarTurno(boolean atacaP1, boolean esEspecial) {
        PersonajeBase p1 = (PersonajeBase) vista.getCmbCombatiente1().getSelectedItem();
        PersonajeBase p2 = (PersonajeBase) vista.getCmbCombatiente2().getSelectedItem();

        if (p1 == null || p2 == null || p1 == p2) {
            throw new IllegalArgumentException("Selecciona dos combatientes distintos para pelear.");
        }
        if (!p1.estaVivo() || !p2.estaVivo()) {
            throw new IllegalArgumentException("Uno de los combatientes ya cayó. Presiona 'Reiniciar Combate'.");
        }

        PersonajeBase atacante = atacaP1 ? p1 : p2;
        PersonajeBase defensor = atacaP1 ? p2 : p1;

        String narracion = esEspecial
                ? atacante.ejecutarHabilidadEspecial(defensor)
                : atacante.atacarBasico(defensor);

        vista.getTxtBitacora().append("[Turno " + turno++ + "] " + narracion + "\n");
        actualizarTarjetasArena();

        if (!defensor.estaVivo()) {
            vista.getTxtBitacora().append("🏆 ¡" + atacante.getNombre() + " ha ganado el combate!\n\n");
        }
    }

    private void actualizarTarjetasArena() {
        PersonajeBase p1 = (PersonajeBase) vista.getCmbCombatiente1().getSelectedItem();
        PersonajeBase p2 = (PersonajeBase) vista.getCmbCombatiente2().getSelectedItem();

        if (p1 != null) {
            vista.mostrarAvatarEnLabel(vista.getLblAvatar1(), p1.getRutaImagen());
            vista.getBarraVida1().setMaximum(p1.getVidaMaxima());
            vista.getBarraVida1().setValue(p1.getVida());
            vista.getBarraVida1().setString("HP: " + p1.getVida() + " / " + p1.getVidaMaxima());
            vista.getLblStats1().setText("Fuerza: " + p1.getFuerza() + " | Poder: " + p1.getPoder() + " | Def: " + p1.getDefensa());
        }
        if (p2 != null) {
            vista.mostrarAvatarEnLabel(vista.getLblAvatar2(), p2.getRutaImagen());
            vista.getBarraVida2().setMaximum(p2.getVidaMaxima());
            vista.getBarraVida2().setValue(p2.getVida());
            vista.getBarraVida2().setString("HP: " + p2.getVida() + " / " + p2.getVidaMaxima());
            vista.getLblStats2().setText("Fuerza: " + p2.getFuerza() + " | Poder: " + p2.getPoder() + " | Def: " + p2.getDefensa());
        }
    }
}
