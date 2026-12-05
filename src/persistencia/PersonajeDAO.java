package persistencia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.*;

public class PersonajeDAO {

    public void insertar(PersonajeBase p) throws SQLException {
        String sql = "INSERT INTO personajes (id, nombre, tipo_clase, vida, vida_maxima, "
                + "fuerza, poder, defensa, arma, ruta_imagen, atributos_extra) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getTipoClase());
            ps.setInt(4, p.getVida());
            ps.setInt(5, p.getVidaMaxima());
            ps.setInt(6, p.getFuerza());
            ps.setInt(7, p.getPoder());
            ps.setInt(8, p.getDefensa());
            ps.setString(9, p.getArma());
            ps.setString(10, p.getRutaImagen());
            ps.setString(11, p.serializarAtributosExtra());
            ps.executeUpdate();
        }
    }

    public List<PersonajeBase> listarTodos() throws SQLException {
        List<PersonajeBase> lista = new ArrayList<>();
        String sql = "SELECT * FROM personajes ORDER BY id ASC";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PersonajeBase p = reconstruirSubclase(rs);
                if (p != null) {
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public boolean actualizar(PersonajeBase p) throws SQLException {
        String sql = "UPDATE personajes SET nombre=?, tipo_clase=?, vida=?, vida_maxima=?, "
                + "fuerza=?, poder=?, defensa=?, arma=?, ruta_imagen=?, atributos_extra=? WHERE id=?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTipoClase());
            ps.setInt(3, p.getVida());
            ps.setInt(4, p.getVidaMaxima());
            ps.setInt(5, p.getFuerza());
            ps.setInt(6, p.getPoder());
            ps.setInt(7, p.getDefensa());
            ps.setString(8, p.getArma());
            ps.setString(9, p.getRutaImagen());
            ps.setString(10, p.serializarAtributosExtra());
            ps.setString(11, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM personajes WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void intercambiarArmas(String id1, String armaNueva1, String id2, String armaNueva2) throws SQLException {
        String sql = "UPDATE personajes SET arma = ? WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, armaNueva1);
                ps.setString(2, id1);
                ps.executeUpdate();

                ps.setString(1, armaNueva2);
                ps.setString(2, id2);
                ps.executeUpdate();

                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private PersonajeBase reconstruirSubclase(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String nombre = rs.getString("nombre");
        String tipo = rs.getString("tipo_clase");
        int vida = rs.getInt("vida");
        int vidaMax = rs.getInt("vida_maxima");
        int fuerza = rs.getInt("fuerza");
        int poder = rs.getInt("poder");
        int defensa = rs.getInt("defensa");
        String arma = rs.getString("arma");
        String rutaImg = rs.getString("ruta_imagen");
        String extraRaw = rs.getString("atributos_extra");
        String[] ext = (extraRaw != null && !extraRaw.isEmpty()) ? extraRaw.split(";") : new String[0];

        PersonajeBase p;
        switch (tipo) {
            case "Orco":
                p = (ext.length >= 4)
                        ? new Orco(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), ext[1], ext[2], ext[3])
                        : new Orco(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Ninfa":
                p = (ext.length >= 3)
                        ? new Ninfa(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                ext[0], Integer.parseInt(ext[1]), Integer.parseInt(ext[2]))
                        : new Ninfa(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Polinene":
                p = (ext.length >= 3)
                        ? new Polinene(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), Integer.parseInt(ext[1]), Boolean.parseBoolean(ext[2]))
                        : new Polinene(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Arquero":
                p = (ext.length >= 2)
                        ? new Arquero(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), ext[1])
                        : new Arquero(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Bardo":
                p = (ext.length >= 1)
                        ? new Bardo(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]))
                        : new Bardo(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Golem":
                p = (ext.length >= 2)
                        ? new Golem(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), ext[1])
                        : new Golem(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Saiyan":
                p = (ext.length >= 4)
                        ? new Saiyan(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Boolean.parseBoolean(ext[0]), Integer.parseInt(ext[1]), Integer.parseInt(ext[2]), Integer.parseInt(ext[3]))
                        : new Saiyan(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Caballero":
                p = (ext.length >= 4)
                        ? new Caballero(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), Integer.parseInt(ext[1]), Boolean.parseBoolean(ext[2]), ext[3])
                        : new Caballero(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Barbaro":
                p = (ext.length >= 3)
                        ? new Barbaro(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), Integer.parseInt(ext[1]), ext[2])
                        : new Barbaro(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            case "Stand":
                p = (ext.length >= 4)
                        ? new Stand(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg,
                                Integer.parseInt(ext[0]), ext[1], ext[2], ext[3])
                        : new Stand(id, nombre, vidaMax, fuerza, poder, defensa, arma, rutaImg);
                break;
            default:
                return null;
        }
        p.setVida(vida); // Restaura la vida actual si estaba herido
        return p;
    }
}
