package controlador;

import jakarta.persistence.PersistenceException;
import java.awt.GridLayout;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;
import modelo.*;
import persistencia.BatallaHibernateDAO;
import validacion.ValidadorPersonaje;
import vista.ArenaBatallaVista;

public class ArenaControlador extends MouseAdapter implements ActionListener {

    private final GestorArenaModelo modelo;
    private final ArenaBatallaVista vista;
    private final BatallaHibernateDAO batallaDAO = new BatallaHibernateDAO();
    private String rutaAvatarActual = "";
    private Object[] extrasActuales = null;
    private boolean cargandoFila = false;
    private int turno = 1;

    public ArenaControlador(GestorArenaModelo modelo, ArenaBatallaVista vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.vista.setControlador(this, this);
        // Pobla la JTable y los JComboBox con lo que venga de MySQL
        this.vista.refrescarTabla(modelo.obtenerTodos());
        actualizarTarjetasArena();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object fuente = e.getSource();

        try {
            if (fuente == vista.getCmbClase()) {
                if (!cargandoFila) {
                    extrasActuales = null;
                    vista.getLblResumenExtra().setText("Por defecto");
                }
            } else if (fuente == vista.getBtnConfigurarClase()) {
                abrirDialogoAtributosClase();

            } else if (fuente == vista.getBtnSubirAvatar()) {
                String ruta = vista.abrirSelectorImagen();
                if (ruta != null && ValidadorPersonaje.esImagenValida(ruta)) {
                    this.rutaAvatarActual = ruta;
                }
            } else if (fuente == vista.getBtnGuardar()) {
                PersonajeBase nuevo = construirDesdeFormulario();
                modelo.agregar(nuevo);
                vista.refrescarTabla(modelo.obtenerTodos());
                limpiarEstadoFormulario();
                JOptionPane.showMessageDialog(vista, "Combatiente guardado en MySQL exitosamente.");

            } else if (fuente == vista.getBtnActualizar()) {
                PersonajeBase actualizado = construirDesdeFormulario();
                if (modelo.actualizar(actualizado)) {
                    vista.refrescarTabla(modelo.obtenerTodos());
                    limpiarEstadoFormulario();
                    JOptionPane.showMessageDialog(vista, "Combatiente actualizado en MySQL.");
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
                    limpiarEstadoFormulario();
                    JOptionPane.showMessageDialog(vista, "Combatiente eliminado de MySQL.");
                }

            } else if (fuente == vista.getBtnLimpiar()) {
                limpiarEstadoFormulario();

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
                registrarBatallaConHibernate();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista, "Error numérico: Verifica que todos los campos numéricos sean enteros válidos.",
                    "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(vista, ex.getMessage(),
                    "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(vista, "Error SQL (JDBC): " + ex.getMessage(),
                    "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException ex) {
            JOptionPane.showMessageDialog(vista, "Error ORM (Hibernate): " + ex.getMessage(),
                    "Error de Persistencia", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarBatallaConHibernate() {
        PersonajeBase p1 = (PersonajeBase) vista.getCmbCombatiente1().getSelectedItem();
        PersonajeBase p2 = (PersonajeBase) vista.getCmbCombatiente2().getSelectedItem();

        if (p1 == null || p2 == null || p1 == p2) {
            throw new IllegalArgumentException("Selecciona dos combatientes distintos antes de registrar la batalla.");
        }
        if (p1.estaVivo() && p2.estaVivo()) {
            throw new IllegalArgumentException("El combate aún no termina. Uno de los combatientes debe llegar a 0 HP.");
        }

        PersonajeBase ganador = p1.estaVivo() ? p1 : p2;
        PersonajeBase perdedor = p1.estaVivo() ? p2 : p1;
        String resumen = "Victoria de " + ganador.getNombre() + " (" + ganador.getTipoClase()
                + ") sobre " + perdedor.getNombre() + " (" + perdedor.getTipoClase()
                + ") con " + ganador.getVida() + " HP restantes.";

        HistorialBatalla historial = new HistorialBatalla(
                ganador.getId(),
                ganador.getNombre(),
                perdedor.getNombre(),
                turno - 1,
                resumen
        );

        batallaDAO.registrarBatalla(historial);
        JOptionPane.showMessageDialog(vista,
                "¡Batalla registrada en MySQL mediante Hibernate ORM!\nGanador: " + ganador.getNombre(),
                "Historial Guardado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarEstadoFormulario() {
        vista.limpiarFormulario();
        rutaAvatarActual = "";
        extrasActuales = null;
    }

    private void abrirDialogoAtributosClase() {
        String clase = vista.getClaseSeleccionada();
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));

        JTextField c1 = new JTextField();
        JTextField c2 = new JTextField();
        JTextField c3 = new JTextField();
        JTextField c4 = new JTextField();
        JCheckBox chk = new JCheckBox("Sí / Activado", true);

        switch (clase) {
            case "Orco":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "4");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "Grande");
                c3.setText(extrasActuales != null ? extrasActuales[2].toString() : "Verde");
                c4.setText(extrasActuales != null ? extrasActuales[3].toString() : "Hombreras de hierro");
                panel.add(new JLabel("Colmillos (int):"));
                panel.add(c1);
                panel.add(new JLabel("Tamaño:"));
                panel.add(c2);
                panel.add(new JLabel("Color:"));
                panel.add(c3);
                panel.add(new JLabel("Aditamento:"));
                panel.add(c4);
                break;
            case "Ninfa":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "Agua");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "25");
                c3.setText(extrasActuales != null ? extrasActuales[2].toString() : "100");
                panel.add(new JLabel("Elemento:"));
                panel.add(c1);
                panel.add(new JLabel("Nivel Seducción (int):"));
                panel.add(c2);
                panel.add(new JLabel("Experiencia (int):"));
                panel.add(c3);
                break;
            case "Polinene":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "50");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "80");
                chk.setSelected(extrasActuales != null ? (boolean) extrasActuales[2] : true);
                panel.add(new JLabel("Polimonedas (int):"));
                panel.add(c1);
                panel.add(new JLabel("Inteligencia (int):"));
                panel.add(c2);
                panel.add(new JLabel("¿Tamear Burrito?:"));
                panel.add(chk);
                break;
            case "Arquero":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "30");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "Flecha");
                panel.add(new JLabel("Rango metros (int):"));
                panel.add(c1);
                panel.add(new JLabel("Munición:"));
                panel.add(c2);
                break;
            case "Bardo":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "30");
                panel.add(new JLabel("Inspiración (int):"));
                panel.add(c1);
                break;
            case "Golem":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "90");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "Tierra");
                panel.add(new JLabel("Resistencia (int):"));
                panel.add(c1);
                panel.add(new JLabel("Elemento:"));
                panel.add(c2);
                break;
            case "Saiyan":
                chk.setSelected(extrasActuales != null ? (boolean) extrasActuales[0] : true);
                c1.setText(extrasActuales != null ? extrasActuales[1].toString() : "50");
                c2.setText(extrasActuales != null ? extrasActuales[2].toString() : "10");
                c3.setText(extrasActuales != null ? extrasActuales[3].toString() : "100");
                panel.add(new JLabel("¿Tiene Cola?:"));
                panel.add(chk);
                panel.add(new JLabel("Células Z (int):"));
                panel.add(c1);
                panel.add(new JLabel("Zenkai (int):"));
                panel.add(c2);
                panel.add(new JLabel("Ki Inicial (int):"));
                panel.add(c3);
                break;
            case "Caballero":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "60");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "50");
                chk.setSelected(extrasActuales != null ? (boolean) extrasActuales[2] : true);
                c3.setText(extrasActuales != null ? extrasActuales[3].toString() : "Corcel Blindado");
                panel.add(new JLabel("Armadura (int):"));
                panel.add(c1);
                panel.add(new JLabel("Resistencia (int):"));
                panel.add(c2);
                panel.add(new JLabel("¿Porta Escudo?:"));
                panel.add(chk);
                panel.add(new JLabel("Criatura de Apoyo:"));
                panel.add(c3);
                break;
            case "Barbaro":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "100");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "60");
                c3.setText(extrasActuales != null ? extrasActuales[2].toString() : "Hacha Secundaria");
                panel.add(new JLabel("Estamina (int):"));
                panel.add(c1);
                panel.add(new JLabel("Resistencia (int):"));
                panel.add(c2);
                panel.add(new JLabel("Arma Adicional:"));
                panel.add(c3);
                break;
            case "Stand":
                c1.setText(extrasActuales != null ? extrasActuales[0].toString() : "10");
                c2.setText(extrasActuales != null ? extrasActuales[1].toString() : "Corto Alcance");
                c3.setText(extrasActuales != null ? extrasActuales[2].toString() : "¡ORA ORA ORA!");
                c4.setText(extrasActuales != null ? extrasActuales[3].toString() : "Jotaro");
                panel.add(new JLabel("Rango (int):"));
                panel.add(c1);
                panel.add(new JLabel("Tipo Stand:"));
                panel.add(c2);
                panel.add(new JLabel("Grito / Frase:"));
                panel.add(c3);
                panel.add(new JLabel("Usuario:"));
                panel.add(c4);
                break;
        }

        int res = JOptionPane.showConfirmDialog(vista, panel, "Atributos de " + clase,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (res == JOptionPane.OK_OPTION) {
            switch (clase) {
                case "Orco":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), c2.getText().trim(), c3.getText().trim(), c4.getText().trim()};
                    break;
                case "Ninfa":
                    extrasActuales = new Object[]{c1.getText().trim(), Integer.parseInt(c2.getText().trim()), Integer.parseInt(c3.getText().trim())};
                    break;
                case "Polinene":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), Integer.parseInt(c2.getText().trim()), chk.isSelected()};
                    break;
                case "Arquero":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), c2.getText().trim()};
                    break;
                case "Bardo":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim())};
                    break;
                case "Golem":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), c2.getText().trim()};
                    break;
                case "Saiyan":
                    extrasActuales = new Object[]{chk.isSelected(), Integer.parseInt(c1.getText().trim()), Integer.parseInt(c2.getText().trim()), Integer.parseInt(c3.getText().trim())};
                    break;
                case "Caballero":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), Integer.parseInt(c2.getText().trim()), chk.isSelected(), c3.getText().trim()};
                    break;
                case "Barbaro":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), Integer.parseInt(c2.getText().trim()), c3.getText().trim()};
                    break;
                case "Stand":
                    extrasActuales = new Object[]{Integer.parseInt(c1.getText().trim()), c2.getText().trim(), c3.getText().trim(), c4.getText().trim()};
                    break;
            }
            vista.getLblResumenExtra().setText("Personalizado ✓");
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int fila = vista.getTablaPersonajes().getSelectedRow();
        if (fila >= 0) {
            String id = vista.getTablaPersonajes().getValueAt(fila, 0).toString();
            PersonajeBase p = modelo.buscarPorId(id);
            if (p != null) {
                cargandoFila = true;
                vista.getTxtId().setText(p.getId());
                vista.getTxtId().setEditable(false);
                vista.getTxtNombre().setText(p.getNombre());
                vista.getTxtVida().setText(String.valueOf(p.getVidaMaxima()));
                vista.getTxtFuerza().setText(String.valueOf(p.getFuerza()));
                vista.getTxtPoder().setText(String.valueOf(p.getPoder()));
                vista.getTxtDefensa().setText(String.valueOf(p.getDefensa()));
                vista.getTxtArma().setText(p.getArma());
                vista.getCmbClase().setSelectedItem(p.getTipoClase());
                this.extrasActuales = extraerArregloExtras(p);
                vista.getLblResumenExtra().setText(p.serializarAtributosExtra());
                this.rutaAvatarActual = p.getRutaImagen();
                vista.mostrarAvatarEnLabel(vista.getLblPreviewAvatar(), this.rutaAvatarActual);
                cargandoFila = false;
            }
        }
    }

    private Object[] extraerArregloExtras(PersonajeBase p) {
        if (p instanceof Orco) {
            Orco o = (Orco) p;
            return new Object[]{o.getColmillos(), o.getTamano(), o.getColor(), o.getAditamento()};
        }
        if (p instanceof Ninfa) {
            Ninfa n = (Ninfa) p;
            return new Object[]{n.getElemento(), n.getNivelSeduccion(), n.getExperiencia()};
        }
        if (p instanceof Polinene) {
            Polinene po = (Polinene) p;
            return new Object[]{po.getCantidadPolimonedas(), po.getInteligencia(), po.isTamear()};
        }
        if (p instanceof Arquero) {
            Arquero a = (Arquero) p;
            return new Object[]{a.getRango(), a.getMunicion()};
        }
        if (p instanceof Bardo) {
            return new Object[]{((Bardo) p).getInspiracion()};
        }
        if (p instanceof Golem) {
            Golem g = (Golem) p;
            return new Object[]{g.getResistencia(), g.getElemento()};
        }
        if (p instanceof Saiyan) {
            Saiyan s = (Saiyan) p;
            return new Object[]{s.isCola(), s.getCelulasZ(), s.getZenkai(), s.getKi()};
        }
        if (p instanceof Caballero) {
            Caballero c = (Caballero) p;
            return new Object[]{c.getArmadura(), c.getResistencia(), c.isEscudo(), c.getCriaturaApoyo()};
        }
        if (p instanceof Barbaro) {
            Barbaro b = (Barbaro) p;
            return new Object[]{b.getEstamina(), b.getResistencia(), b.getArmaAdicional()};
        }
        if (p instanceof Stand) {
            Stand st = (Stand) p;
            return new Object[]{st.getRango(), st.getTipo(), st.getFrase(), st.getUsuario()};
        }
        return null;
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
                return (extrasActuales != null)
                        ? new Orco(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (String) extrasActuales[1], (String) extrasActuales[2], (String) extrasActuales[3])
                        : new Orco(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Ninfa":
                return (extrasActuales != null)
                        ? new Ninfa(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (String) extrasActuales[0], (int) extrasActuales[1], (int) extrasActuales[2])
                        : new Ninfa(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Polinene":
                return (extrasActuales != null)
                        ? new Polinene(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (int) extrasActuales[1], (boolean) extrasActuales[2])
                        : new Polinene(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Arquero":
                return (extrasActuales != null)
                        ? new Arquero(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (String) extrasActuales[1])
                        : new Arquero(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Bardo":
                return (extrasActuales != null)
                        ? new Bardo(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0])
                        : new Bardo(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Golem":
                return (extrasActuales != null)
                        ? new Golem(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (String) extrasActuales[1])
                        : new Golem(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Saiyan":
                return (extrasActuales != null)
                        ? new Saiyan(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (boolean) extrasActuales[0], (int) extrasActuales[1], (int) extrasActuales[2], (int) extrasActuales[3])
                        : new Saiyan(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Caballero":
                return (extrasActuales != null)
                        ? new Caballero(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (int) extrasActuales[1], (boolean) extrasActuales[2], (String) extrasActuales[3])
                        : new Caballero(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Barbaro":
                return (extrasActuales != null)
                        ? new Barbaro(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (int) extrasActuales[1], (String) extrasActuales[2])
                        : new Barbaro(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
            case "Stand":
                return (extrasActuales != null)
                        ? new Stand(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual,
                                (int) extrasActuales[0], (String) extrasActuales[1], (String) extrasActuales[2], (String) extrasActuales[3])
                        : new Stand(id, nombre, vida, fuerza, poder, defensa, arma, rutaAvatarActual);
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
