package cinemagenta.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import cinemagenta.model.Pelicula;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


/**
 * Aqui se crea el panel que el usuario visualiza, posee multiples secciones
 * VentanaPrincipal crea el campo general, es la ventana inicial con sus medidas y titulo
 * inicializarComponentes crea los botones y los campos de texto, tambien crea una tabla
 * en la cual se puede visualizar el contenido de la base de datos y los resultados de busqueda
 * la tabla permite seleccionar con el click los datos de las peliculas que se desean eliminar o modificar
 */

public class VentanaPrincipal extends JFrame {

    // Hacemos los componentes publicos para que el Controlador los pueda acceder
    public JTextField txtId, txtTitulo, txtDirector, txtAnio, txtDuracion, txtGenero;
    public JButton btnAgregar, btnModificar, btnEliminar, btnListar, btnLimpiar;
    public JTable tablaPeliculas;
    public DefaultTableModel modeloTabla;
    public JTextField txtBusqueda;
    public JButton btnBuscar;
    
    
    

    public VentanaPrincipal() {
        setTitle("Administrador de Películas - CineMagenta");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//<- Cuando se cierre la ventana el compilador indicara BUILD SUCCESS
        
        inicializarComponentes();
        // El controlador se encargara de agregar los listeners
    }

    
    
    /**
     * El inicializadorComponentes es la parte mas extensa
     * Y aunque posee multiples comentarios se recomienda leer detenidamente antes de modificar
     */
    private void inicializarComponentes() {
    //Crea el marco
    setLayout(new BorderLayout(10, 10));

    // --- PANEL DEL FORMULARIO (Norte/Arriba) --- 
    JPanel panelFormulario = new JPanel(new GridBagLayout());
    panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos de la Película"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.anchor = GridBagConstraints.EAST;
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.gridx = 0;
    gbc.gridy = 0;
    
    
    panelFormulario.add(new JLabel("ID:"), gbc);
    gbc.gridx = 1;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    txtId = new JTextField(10);
    txtId.setEditable(false);//El usuario no crea los ID por eso esta FALSE
    panelFormulario.add(txtId, gbc);
    gbc.gridx = 2;
    gbc.anchor = GridBagConstraints.EAST;
    gbc.weightx = 0.0;
    
    
    panelFormulario.add(new JLabel("Título:"), gbc);
    gbc.gridx = 3;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;
    txtTitulo = new JTextField(10);
    panelFormulario.add(txtTitulo, gbc);
    gbc.gridy = 1;
    gbc.gridx = 0;
    gbc.anchor = GridBagConstraints.EAST;
    gbc.weightx = 0.0;
   
    
    
    panelFormulario.add(new JLabel("Director:"), gbc);
    gbc.gridx = 1;
    gbc.gridwidth = 1;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;
    txtDirector = new JTextField(3);
    panelFormulario.add(txtDirector, gbc);
    gbc.gridwidth = 1;
    gbc.gridy = 2;
    gbc.gridx = 0;
    gbc.anchor = GridBagConstraints.EAST;
    gbc.weightx = 0.0;
   
    
    
    panelFormulario.add(new JLabel("Año:"), gbc);
    gbc.gridx = 1;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;
    txtAnio = new JTextField(10);
    panelFormulario.add(txtAnio, gbc);
    gbc.gridx = 2;
    gbc.anchor = GridBagConstraints.EAST;
    gbc.weightx = 0.0;
    
    
    
    panelFormulario.add(new JLabel("Duración (min):"), gbc);
    gbc.gridx = 3;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;
    txtDuracion = new JTextField(10);
    panelFormulario.add(txtDuracion, gbc);
    gbc.gridy = 3;
    gbc.gridx = 0;
    gbc.anchor = GridBagConstraints.EAST;
    gbc.weightx = 0.0;
    
    
    
    panelFormulario.add(new JLabel("Género:"), gbc);
    gbc.gridx = 1;
    gbc.anchor = GridBagConstraints.WEST;
    gbc.weightx = 1.0;
    txtGenero = new JTextField(10);
    panelFormulario.add(txtGenero, gbc);
    
    
    // --- PANEL DE BOTONES  ---
    JPanel panelBotones = new JPanel();
    btnAgregar = new JButton("Agregar");
    btnModificar = new JButton("Modificar");
    btnEliminar = new JButton("Eliminar");
    btnListar = new JButton("Listar");
    btnLimpiar = new JButton("Limpiar");
    
    panelBotones.add(btnAgregar);
    panelBotones.add(btnModificar);
    panelBotones.add(btnEliminar);
    panelBotones.add(btnListar);
    panelBotones.add(btnLimpiar);

    gbc.gridy = 4;
    gbc.gridx = 0;
    gbc.gridwidth = 4;
    gbc.anchor = GridBagConstraints.CENTER;
    gbc.fill = GridBagConstraints.NONE;
    panelFormulario.add(panelBotones, gbc);


    add(panelFormulario, BorderLayout.NORTH);

    // --- PANEL CENTRAL (Contendrá la búsqueda y la tabla) ---
    JPanel panelCentral = new JPanel(new BorderLayout(5, 5));

    // --- PANEL DE BÚSQUEDA ---
    JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
    panelBusqueda.setBorder(BorderFactory.createTitledBorder("Filtro"));
    panelBusqueda.add(new JLabel("Buscar por Título:"));
    txtBusqueda = new JTextField(25); // Campo de texto de 25 columnas de ancho
    btnBuscar = new JButton("Buscar");
    panelBusqueda.add(txtBusqueda);
    panelBusqueda.add(btnBuscar);
    
    panelCentral.add(panelBusqueda, BorderLayout.NORTH); // Añadimos el panel de búsqueda arriba

    // --- PANEL DE LA TABLA --- 
    String[] columnas = {"ID", "Título", "Director", "Año", "Duración", "Género"};
    modeloTabla = new DefaultTableModel(columnas, 0);
    tablaPeliculas = new JTable(modeloTabla);
    panelCentral.add(new JScrollPane(tablaPeliculas), BorderLayout.CENTER); // La tabla va en el centro
    
    add(panelCentral, BorderLayout.CENTER); // El panel central completo va en el centro del frame
    
    // El MouseListener con esto escuchamos cuando el usuario hace click
    tablaPeliculas.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            int filaSeleccionada = tablaPeliculas.getSelectedRow();
            if (filaSeleccionada >= 0) {
                txtId.setText(modeloTabla.getValueAt(filaSeleccionada, 0).toString());
                txtTitulo.setText(modeloTabla.getValueAt(filaSeleccionada, 1).toString());
                txtDirector.setText(modeloTabla.getValueAt(filaSeleccionada, 2).toString());
                txtAnio.setText(modeloTabla.getValueAt(filaSeleccionada, 3).toString());
                txtDuracion.setText(modeloTabla.getValueAt(filaSeleccionada, 4).toString());
                txtGenero.setText(modeloTabla.getValueAt(filaSeleccionada, 5).toString());
            }
        }
    });
}

    //Vacia los campos de texto cuando hacemos click
    public void limpiarCampos() {
        txtId.setText("");
        txtTitulo.setText("");
        txtDirector.setText("");
        txtAnio.setText("");
        txtDuracion.setText("");
        txtGenero.setText("");
    }
    
    //Actualiza la visualizacion de la tabla cambiando la que el usuario observa, por la que solicita al buscar 
    //Basicamente cambia unas listas por otras
    public void actualizarTabla(List<Pelicula> peliculas) {
        modeloTabla.setRowCount(0); // Limpiamos la tabla
        for (Pelicula p : peliculas) {
            Object[] fila = {
                p.getId(), p.getTitulo(), p.getDirector(),
                p.getAnio(), p.getDuracion(), p.getGenero()
            };
            modeloTabla.addRow(fila);
        }
    }
    
    //Muestra una ventana de dialogo
    public void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    // Getters para que el controlador acceda a los componentes
    public JTextField getTxtId() { return txtId; }
    public JTextField getTxtTitulo() { return txtTitulo; }
    public JTextField getTxtDirector() { return txtDirector; }
    public JTextField getTxtAnio() { return txtAnio; }
    public JTextField getTxtDuracion() { return txtDuracion; }
    public JTextField getTxtGenero() { return txtGenero; }
    public JTextField getTxtBusqueda() { return txtBusqueda; }
}
