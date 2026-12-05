package vista;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import modelo.PersonajeBase;

public class ArenaBatallaVista extends JFrame {

    // Componentes Pestaña 1: CRUD
    private JTextField txtId, txtNombre, txtVida, txtFuerza, txtPoder, txtDefensa, txtArma;
    private JComboBox<String> cmbClase;
    private JButton btnConfigurarClase, btnSubirAvatar, btnGuardar, btnActualizar, btnEliminar, btnLimpiar;
    private JLabel lblResumenExtra, lblPreviewAvatar;
    private JTable tablaPersonajes;
    private DefaultTableModel modeloTabla;

    // Componentes Pestaña 2: Arena de Combate
    private JComboBox<PersonajeBase> cmbCombatiente1, cmbCombatiente2;
    private JLabel lblAvatar1, lblAvatar2, lblStats1, lblStats2;
    private JProgressBar barraVida1, barraVida2;
    private JButton btnAtacar1, btnEspecial1, btnAtacar2, btnEspecial2;
    private JButton btnReiniciarCombate, btnRegistrarBatallaBD;
    private JTextArea txtBitacora;

    public ArenaBatallaVista() {
        setTitle("Arena de Batalla POO - UPIICSA");
        setSize(1060, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Forja de Personajes (CRUD)", crearPanelCRUD());
        pestanas.addTab("2. Arena de Combate", crearPanelArena());

        add(pestanas);
    }

    private JPanel crearPanelCRUD() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- IZQUIERDA: FORMULARIO ---
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(new TitledBorder("Registro de Combatientes"));
        panelForm.setPreferredSize(new Dimension(435, 600));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(15);
        txtNombre = new JTextField(15);
        txtVida = new JTextField(15);
        txtFuerza = new JTextField(15);
        txtPoder = new JTextField(15);
        txtDefensa = new JTextField(15);
        txtArma = new JTextField(15);

        restringirSoloNumeros(txtVida);
        restringirSoloNumeros(txtFuerza);
        restringirSoloNumeros(txtPoder);
        restringirSoloNumeros(txtDefensa);

        String[] clases = {"Orco", "Ninfa", "Polinene", "Arquero", "Bardo",
            "Golem", "Saiyan", "Caballero", "Barbaro", "Stand"};
        cmbClase = new JComboBox<>(clases);
        btnConfigurarClase = new JButton("Configurar Extras...");
        lblResumenExtra = new JLabel("Por defecto");
        lblResumenExtra.setForeground(new Color(70, 70, 70));

        JPanel panelClase = new JPanel(new BorderLayout(5, 0));
        panelClase.add(cmbClase, BorderLayout.CENTER);
        panelClase.add(btnConfigurarClase, BorderLayout.EAST);

        agregarCampo(panelForm, gbc, 0, new JLabel("ID (PER-000):"), txtId);
        agregarCampo(panelForm, gbc, 1, new JLabel("Nombre:"), txtNombre);
        agregarCampo(panelForm, gbc, 2, new JLabel("Vida (50-1000):"), txtVida);
        agregarCampo(panelForm, gbc, 3, new JLabel("Fuerza (10-250):"), txtFuerza);
        agregarCampo(panelForm, gbc, 4, new JLabel("Poder (10-250):"), txtPoder);
        agregarCampo(panelForm, gbc, 5, new JLabel("Defensa (0-150):"), txtDefensa);
        agregarCampo(panelForm, gbc, 6, new JLabel("Arma de Combate:"), txtArma);
        agregarCampo(panelForm, gbc, 7, new JLabel("Clase:"), panelClase);
        agregarCampo(panelForm, gbc, 8, new JLabel("Atributos Clase:"), lblResumenExtra);

        // Sección Avatar
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.weightx = 0.35;
        panelForm.add(new JLabel("Avatar:"), gbc);

        JPanel panelAvatar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lblPreviewAvatar = new JLabel("Sin imagen", SwingConstants.CENTER);
        lblPreviewAvatar.setPreferredSize(new Dimension(90, 90));
        lblPreviewAvatar.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        btnSubirAvatar = new JButton("Subir Avatar");
        btnSubirAvatar.setBackground(new Color(30, 100, 200));
        btnSubirAvatar.setForeground(Color.WHITE);
        panelAvatar.add(lblPreviewAvatar);
        panelAvatar.add(btnSubirAvatar);

        gbc.gridx = 1;
        gbc.gridy = 9;
        gbc.weightx = 0.65;
        panelForm.add(panelAvatar, gbc);

        // Botones CRUD
        JPanel panelBotones = new JPanel(new GridLayout(1, 4, 5, 5));
        btnGuardar = crearBotonColor("Guardar", new Color(40, 160, 60));
        btnActualizar = crearBotonColor("Actualizar", new Color(230, 120, 20));
        btnEliminar = crearBotonColor("Eliminar", new Color(200, 40, 40));
        btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 5, 5, 5);
        panelForm.add(panelBotones, gbc);

        // --- DERECHA: TABLA ---
        String[] columnas = {"ID", "Nombre", "Clase", "Vida", "Fuerza", "Poder", "Defensa", "Arma", "Extras", "Ruta Imagen"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPersonajes = new JTable(modeloTabla);
        tablaPersonajes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tablaPersonajes);
        scrollTabla.setBorder(new TitledBorder("Roster de Combatientes Registrados"));

        panelPrincipal.add(panelForm, BorderLayout.WEST);
        panelPrincipal.add(scrollTabla, BorderLayout.CENTER);
        return panelPrincipal;
    }

    private JPanel crearPanelArena() {
        JPanel panelArena = new JPanel(new BorderLayout(10, 10));
        panelArena.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelRing = new JPanel(new GridLayout(1, 2, 20, 10));

        cmbCombatiente1 = new JComboBox<>();
        lblAvatar1 = new JLabel("P1", SwingConstants.CENTER);
        lblAvatar1.setPreferredSize(new Dimension(110, 110));
        lblAvatar1.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        barraVida1 = new JProgressBar(0, 100);
        barraVida1.setStringPainted(true);
        barraVida1.setForeground(new Color(40, 170, 60));
        lblStats1 = new JLabel("Selecciona un combatiente", SwingConstants.CENTER);
        btnAtacar1 = crearBotonColor("Atacar (Físico)", new Color(190, 35, 35));
        btnEspecial1 = crearBotonColor("Habilidad Especial", new Color(25, 100, 195));

        JPanel card1 = construirTarjetaCombatiente("Combatiente 1", cmbCombatiente1, lblAvatar1, barraVida1, lblStats1, btnAtacar1, btnEspecial1);

        cmbCombatiente2 = new JComboBox<>();
        lblAvatar2 = new JLabel("P2", SwingConstants.CENTER);
        lblAvatar2.setPreferredSize(new Dimension(110, 110));
        lblAvatar2.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        barraVida2 = new JProgressBar(0, 100);
        barraVida2.setStringPainted(true);
        barraVida2.setForeground(new Color(40, 170, 60));
        lblStats2 = new JLabel("Selecciona un combatiente", SwingConstants.CENTER);
        btnAtacar2 = crearBotonColor("Atacar (Físico)", new Color(190, 35, 35));
        btnEspecial2 = crearBotonColor("Habilidad Especial", new Color(25, 100, 195));

        JPanel card2 = construirTarjetaCombatiente("Combatiente 2", cmbCombatiente2, lblAvatar2, barraVida2, lblStats2, btnAtacar2, btnEspecial2);

        panelRing.add(card1);
        panelRing.add(card2);

        txtBitacora = new JTextArea(11, 50);
        txtBitacora.setEditable(false);
        txtBitacora.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollBitacora = new JScrollPane(txtBitacora);
        scrollBitacora.setBorder(new TitledBorder("Bitácora del Combate (Registro en Tiempo Real)"));

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnReiniciarCombate = new JButton("Reiniciar Combate");
        btnRegistrarBatallaBD = crearBotonColor("Registrar Batalla en BD", new Color(35, 150, 55));
        panelSur.add(btnReiniciarCombate);
        panelSur.add(btnRegistrarBatallaBD);

        panelArena.add(panelRing, BorderLayout.NORTH);
        panelArena.add(scrollBitacora, BorderLayout.CENTER);
        panelArena.add(panelSur, BorderLayout.SOUTH);
        return panelArena;
    }

    private JPanel construirTarjetaCombatiente(String titulo, JComboBox<PersonajeBase> combo,
            JLabel avatar, JProgressBar barra, JLabel stats, JButton btnAtk, JButton btnEsp) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new TitledBorder(titulo));
        panel.add(combo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        centro.add(avatar, BorderLayout.WEST);

        JPanel info = new JPanel(new GridLayout(2, 1, 5, 5));
        info.add(barra);
        info.add(stats);
        centro.add(info, BorderLayout.CENTER);
        panel.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 5));
        botones.add(btnAtk);
        botones.add(btnEsp);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int fila, JLabel etiqueta, JComponent campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.34;
        panel.add(etiqueta, gbc);
        gbc.gridx = 1;
        gbc.gridy = fila;
        gbc.weightx = 0.66;
        panel.add(campo, gbc);
    }

    private JButton crearBotonColor(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    public String abrirSelectorImagen() {
        JFileChooser chooser = new JFileChooser(new File("recursos"));
        chooser.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG)", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            mostrarAvatarEnLabel(lblPreviewAvatar, archivo.getAbsolutePath());
            return archivo.getAbsolutePath();
        }
        return null;
    }

    public void mostrarAvatarEnLabel(JLabel destino, String rutaImagen) {
        if (rutaImagen == null || rutaImagen.trim().isEmpty()) {
            destino.setIcon(null);
            destino.setText("Sin imagen");
            return;
        }
        File imgFile = new File(rutaImagen);
        if (!imgFile.exists()) {
            destino.setIcon(null);
            destino.setText("No hallada");
            return;
        }
        ImageIcon icono = new ImageIcon(rutaImagen);
        Image escalada = icono.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
        destino.setText("");
        destino.setIcon(new ImageIcon(escalada));
    }

    public void restringirSoloNumeros(JTextField campo) {
        campo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar())) {
                    e.consume();
                }
            }
        });
    }

    public void refrescarTabla(List<PersonajeBase> lista) {
        modeloTabla.setRowCount(0);
        cmbCombatiente1.removeAllItems();
        cmbCombatiente2.removeAllItems();

        for (PersonajeBase p : lista) {
            Object[] fila = {
                p.getId(), p.getNombre(), p.getTipoClase(), p.getVida(),
                p.getFuerza(), p.getPoder(), p.getDefensa(), p.getArma(),
                p.serializarAtributosExtra(), p.getRutaImagen()
            };
            modeloTabla.addRow(fila);
            cmbCombatiente1.addItem(p);
            cmbCombatiente2.addItem(p);
        }
    }

    public void limpiarFormulario() {
        txtId.setText("");
        txtId.setEditable(true);
        txtNombre.setText("");
        txtVida.setText("");
        txtFuerza.setText("");
        txtPoder.setText("");
        txtDefensa.setText("");
        txtArma.setText("");
        cmbClase.setSelectedIndex(0);
        lblResumenExtra.setText("Por defecto");
        mostrarAvatarEnLabel(lblPreviewAvatar, null);
    }

    public void setControlador(ActionListener listener, MouseListener mouseListener) {
        cmbClase.addActionListener(listener);
        btnConfigurarClase.addActionListener(listener);
        btnSubirAvatar.addActionListener(listener);
        btnGuardar.addActionListener(listener);
        btnActualizar.addActionListener(listener);
        btnEliminar.addActionListener(listener);
        btnLimpiar.addActionListener(listener);

        cmbCombatiente1.addActionListener(listener);
        cmbCombatiente2.addActionListener(listener);
        btnAtacar1.addActionListener(listener);
        btnEspecial1.addActionListener(listener);
        btnAtacar2.addActionListener(listener);
        btnEspecial2.addActionListener(listener);
        btnReiniciarCombate.addActionListener(listener);
        btnRegistrarBatallaBD.addActionListener(listener);

        tablaPersonajes.addMouseListener(mouseListener);
    }

    // --- GETTERS ---
    public JTextField getTxtId() {
        return txtId;
    }

    public JTextField getTxtNombre() {
        return txtNombre;
    }

    public JTextField getTxtVida() {
        return txtVida;
    }

    public JTextField getTxtFuerza() {
        return txtFuerza;
    }

    public JTextField getTxtPoder() {
        return txtPoder;
    }

    public JTextField getTxtDefensa() {
        return txtDefensa;
    }

    public JTextField getTxtArma() {
        return txtArma;
    }

    public String getClaseSeleccionada() {
        return (String) cmbClase.getSelectedItem();
    }

    public JComboBox<String> getCmbClase() {
        return cmbClase;
    }

    public JButton getBtnConfigurarClase() {
        return btnConfigurarClase;
    }

    public JLabel getLblResumenExtra() {
        return lblResumenExtra;
    }

    public JLabel getLblPreviewAvatar() {
        return lblPreviewAvatar;
    }

    public JTable getTablaPersonajes() {
        return tablaPersonajes;
    }

    public JButton getBtnSubirAvatar() {
        return btnSubirAvatar;
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }

    public JButton getBtnActualizar() {
        return btnActualizar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JComboBox<PersonajeBase> getCmbCombatiente1() {
        return cmbCombatiente1;
    }

    public JComboBox<PersonajeBase> getCmbCombatiente2() {
        return cmbCombatiente2;
    }

    public JLabel getLblAvatar1() {
        return lblAvatar1;
    }

    public JLabel getLblAvatar2() {
        return lblAvatar2;
    }

    public JProgressBar getBarraVida1() {
        return barraVida1;
    }

    public JProgressBar getBarraVida2() {
        return barraVida2;
    }

    public JLabel getLblStats1() {
        return lblStats1;
    }

    public JLabel getLblStats2() {
        return lblStats2;
    }

    public JButton getBtnAtacar1() {
        return btnAtacar1;
    }

    public JButton getBtnEspecial1() {
        return btnEspecial1;
    }

    public JButton getBtnAtacar2() {
        return btnAtacar2;
    }

    public JButton getBtnEspecial2() {
        return btnEspecial2;
    }

    public JButton getBtnReiniciarCombate() {
        return btnReiniciarCombate;
    }

    public JButton getBtnRegistrarBatallaBD() {
        return btnRegistrarBatallaBD;
    }

    public JTextArea getTxtBitacora() {
        return txtBitacora;
    }
}
