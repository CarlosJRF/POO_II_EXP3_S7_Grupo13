package cinemagenta.controller;

import cinemagenta.model.Pelicula;
import cinemagenta.persistence.PeliculaDAO;
import cinemagenta.view.VentanaPrincipal;
import java.util.List;
import javax.swing.JOptionPane;

public class CineController {

    private final VentanaPrincipal view;
    private final PeliculaDAO dao;

    // El constructor ahora recibe la VentanaPrincipal (la vista) y el DAO (el modelo)
    public CineController(VentanaPrincipal view, PeliculaDAO dao) {
        this.view = view;
        this.dao = dao;
        
        // Asignamos los listeners desde el controlador a los botones de la vista
        this.view.btnAgregar.addActionListener(e -> agregarPelicula());
        this.view.btnModificar.addActionListener(e -> actualizarPelicula());
        this.view.btnEliminar.addActionListener(e -> eliminarPelicula());
        this.view.btnListar.addActionListener(e -> listarPeliculas());
        this.view.btnLimpiar.addActionListener(e -> view.limpiarCampos());
        this.view.btnBuscar.addActionListener(e -> buscarPeliculaPorTitulo());
    }

    public void iniciar() {
        // Hacemos visible la ventana y cargamos la lista inicial de películas
        view.setVisible(true);
        listarPeliculas();
    }

    private void listarPeliculas() {
        List<Pelicula> peliculas = dao.listarPeliculas();
        view.actualizarTabla(peliculas);
    }

    private void agregarPelicula() {
        try {
            // 1. Obtenemos los datos de la vista
            String titulo = view.getTxtTitulo().getText();
            String director = view.getTxtDirector().getText();
            String anioStr = view.getTxtAnio().getText();
            String duracionStr = view.getTxtDuracion().getText();
            String genero = view.getTxtGenero().getText();

            // 2. Validamos los datos
            if (titulo.isEmpty() || director.isEmpty() || genero.isEmpty() || anioStr.isEmpty() || duracionStr.isEmpty()) {
                view.mostrarMensaje("Todos los campos son obligatorios.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int anio = Integer.parseInt(anioStr);
            int duracion = Integer.parseInt(duracionStr);

            // 3. Creamos el objeto del modelo
            Pelicula nuevaPelicula = new Pelicula(titulo, director, anio, duracion, genero);
            
            // 4. Invocamos al DAO
            if (dao.agregarPelicula(nuevaPelicula)) {
                view.mostrarMensaje("Película agregada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                view.limpiarCampos();
                listarPeliculas(); // Refrescamos la tabla
            } else {
                view.mostrarMensaje("No se pudo agregar la película.", "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            view.mostrarMensaje("El año y la duración deben ser números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
    * Gestiona la lógica para actualizar una película existente a partir de la interacción del usuario.
    * Obtiene los datos modificados desde los campos de texto de la vista, los valida, y si son correctos,
    * invoca al DAO para persistir los cambios en la base de datos y finalmente refresca la tabla.
    */

    private void actualizarPelicula() {
        try {
            if (view.getTxtId().getText().isEmpty()) {
                view.mostrarMensaje("Por favor, seleccione una película de la tabla para modificar.", "Error de Selección", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int id = Integer.parseInt(view.getTxtId().getText());
            String titulo = view.getTxtTitulo().getText();
            String director = view.getTxtDirector().getText();
            int anio = Integer.parseInt(view.getTxtAnio().getText());
            int duracion = Integer.parseInt(view.getTxtDuracion().getText());
            String genero = view.getTxtGenero().getText();

            if (titulo.isEmpty() || director.isEmpty() || genero.isEmpty()) {
                view.mostrarMensaje("Todos los campos deben estar llenos para modificar.", "Error de Validación", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Pelicula peliculaModificada = new Pelicula(id, titulo, director, anio, duracion, genero);

            if (dao.actualizarPelicula(peliculaModificada)) {
                view.mostrarMensaje("Película actualizada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                view.limpiarCampos();
                listarPeliculas();
            } else {
                view.mostrarMensaje("No se pudo actualizar la película.", "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            view.mostrarMensaje("El ID, año y duración deben ser números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
    * Controla el proceso de eliminación de una película seleccionada en la tabla.
    * Primero, solicita confirmación al usuario mediante un diálogo y, si se acepta, invoca al DAO
    * para borrar el registro de la base de datos, actualizando la vista al finalizar con éxito.
    */

    private void eliminarPelicula() {
        if (view.getTxtId().getText().isEmpty()) {
            view.mostrarMensaje("Por favor, seleccione una película de la tabla para eliminar.", "Error de Selección", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(view, "¿Está seguro de que desea eliminar esta película?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(view.getTxtId().getText());

                if (dao.eliminarPelicula(id)) {
                    view.mostrarMensaje("Película eliminada con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    view.limpiarCampos();
                    listarPeliculas();
                } else {
                    view.mostrarMensaje("No se pudo eliminar la película. Verifique que exista.", "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                view.mostrarMensaje("El ID de la película no es válido.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
    * Filtra las películas mostradas en la tabla según un término de búsqueda ingresado por el usuario.
    * Obtiene el texto del campo de búsqueda, llama al método del DAO para ejecutar una consulta LIKE
    * y actualiza la tabla de la vista para mostrar únicamente las coincidencias encontradas.
    */
    private void buscarPeliculaPorTitulo() {
    // 1. Obtenemos el término de búsqueda de la vista
    String tituloBuscado = view.getTxtBusqueda().getText().trim();

    // Si la búsqueda está vacía, mostramos todas las películas de nuevo
    if (tituloBuscado.isEmpty()) {
        listarPeliculas();
        return;
    }

    // 2. Llamamos al nuevo método del DAO
    List<Pelicula> peliculasEncontradas = dao.buscarPorTitulo(tituloBuscado);

    // 3. Actualizamos la tabla con los resultados
    view.actualizarTabla(peliculasEncontradas);

    //4. Mostrar un mensaje si no se encontraron resultados
    if (peliculasEncontradas.isEmpty()) {
        view.mostrarMensaje("No se encontraron películas con ese título.", "Búsqueda sin resultados", JOptionPane.INFORMATION_MESSAGE);
    }
}
}