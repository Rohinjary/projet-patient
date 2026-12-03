package mg.itu.autonome;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lecteur JSON minimal, fait main (comme JsonUtil dans le framework, mais dans l'autre sens).
 * JSON -> Map (objet), List (tableau), String, Long, Double, Boolean, null.
 */
public class JsonParser {

    private final String texte;
    private int pos = 0;

    private JsonParser(String texte) {
        this.texte = texte;
    }

    public static Object parse(String json) {
        JsonParser p = new JsonParser(json);
        p.sauterEspaces();
        Object valeur = p.lireValeur();
        p.sauterEspaces();
        if (p.pos != p.texte.length()) {
            throw p.erreur("texte en trop apres la fin du JSON");
        }
        return valeur;
    }

    private Object lireValeur() {
        if (pos >= texte.length()) {
            throw erreur("JSON incomplet");
        }
        char c = texte.charAt(pos);
        if (c == '{') return lireObjet();
        if (c == '[') return lireTableau();
        if (c == '"') return lireChaine();
        if (texte.startsWith("true", pos))  { pos += 4; return Boolean.TRUE; }
        if (texte.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
        if (texte.startsWith("null", pos))  { pos += 4; return null; }
        return lireNombre();
    }

    private Map<String, Object> lireObjet() {
        Map<String, Object> map = new LinkedHashMap<>();
        pos++;                                   // {
        sauterEspaces();
        if (texte.charAt(pos) == '}') { pos++; return map; }
        while (true) {
            sauterEspaces();
            String cle = lireChaine();
            sauterEspaces();
            attendre(':');
            sauterEspaces();
            map.put(cle, lireValeur());
            sauterEspaces();
            if (texte.charAt(pos) == ',') { pos++; continue; }
            attendre('}');
            return map;
        }
    }

    private List<Object> lireTableau() {
        List<Object> liste = new ArrayList<>();
        pos++;                                   // [
        sauterEspaces();
        if (texte.charAt(pos) == ']') { pos++; return liste; }
        while (true) {
            sauterEspaces();
            liste.add(lireValeur());
            sauterEspaces();
            if (texte.charAt(pos) == ',') { pos++; continue; }
            attendre(']');
            return liste;
        }
    }

    private String lireChaine() {
        if (texte.charAt(pos) != '"') throw erreur("chaine attendue");
        pos++;                                   // "
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= texte.length()) throw erreur("chaine non terminee");
            char c = texte.charAt(pos++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            char e = texte.charAt(pos++);
            switch (e) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'u':
                    sb.append((char) Integer.parseInt(texte.substring(pos, pos + 4), 16));
                    pos += 4;
                    break;
                default:  sb.append(e);          // \" \\ \/
            }
        }
    }

    private Object lireNombre() {
        int debut = pos;
        while (pos < texte.length() && "+-0123456789.eE".indexOf(texte.charAt(pos)) >= 0) {
            pos++;
        }
        String n = texte.substring(debut, pos);
        if (n.isEmpty()) throw erreur("valeur inattendue");
        if (n.contains(".") || n.contains("e") || n.contains("E")) return Double.parseDouble(n);
        return Long.parseLong(n);
    }

    private void attendre(char c) {
        if (pos >= texte.length() || texte.charAt(pos) != c) throw erreur("'" + c + "' attendu");
        pos++;
    }

    private void sauterEspaces() {
        while (pos < texte.length() && Character.isWhitespace(texte.charAt(pos))) pos++;
    }

    private RuntimeException erreur(String message) {
        return new IllegalArgumentException("JSON invalide (position " + pos + ") : " + message);
    }
}