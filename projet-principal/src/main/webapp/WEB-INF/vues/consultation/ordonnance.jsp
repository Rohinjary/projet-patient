<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, mg.itu.model.Consultation, mg.itu.model.LignePrescription, mg.itu.model.Medicament" %>
<%!
    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    Consultation c = (Consultation) request.getAttribute("consultation");
    List<Medicament> medicaments = (List<Medicament>) request.getAttribute("medicaments");
    String erreur = (String) request.getAttribute("erreur");
    String contexte = request.getContextPath();
%>
<!doctype html>
<html lang="fr">
<head><title>Ordonnance</title></head>
<body>
    <h1>Ordonnance</h1>
    <p>Consultation du <%= esc(c.getDateHeure()) %> · <%= esc(c.getMedecin()) %> · <%= esc(c.getEtablissement()) %></p>
    <p>
        Température <%= c.getTemperature() %> °C · Pouls <%= c.getPouls() %> bpm ·
        Tension <%= c.getTensionSystolique() %>/<%= c.getTensionDiastolique() %> · Poids <%= c.getPoids() %> kg
    </p>
    <% if (c.getOrdonnance().isEmpty()) { %>
        <p>Aucun médicament prescrit.</p>
    <% } else { %>
        <table border="1" cellpadding="5">
            <thead><tr><th>Médicament</th><th>Prises par jour</th><th>Durée (jours)</th></tr></thead>
            <tbody>
                <% for (LignePrescription ligne : c.getOrdonnance()) { %>
                    <tr>
                        <td><%= esc(ligne.getMedicament()) %></td>
                        <td><%= ligne.getPrisesParJour() %></td>
                        <td><%= ligne.getDureeJours() %></td>
                    </tr>
                <% } %>
            </tbody>
        </table>
    <% } %>
    <h2>Ajouter un médicament</h2>
    <% if (erreur != null) { %><p role="alert"><%= esc(erreur) %></p><% } %>
    <form method="post" action="<%= contexte %>/consultation/ligne">
        <input type="hidden" name="consultationId" value="<%= c.getId() %>">
        <p><label>Médicament
            <select name="medicamentId" required>
                <option value="">Choisir un médicament</option>
                <% for (Medicament medicament : medicaments) { %>
                    <option value="<%= medicament.getId() %>"><%= esc(medicament.getNom()) %></option>
                <% } %>
            </select>
        </label></p>
        <p><label>Prises par jour <input type="number" name="prisesParJour" min="1" required></label></p>
        <p><label>Durée (jours) <input type="number" name="dureeJours" min="1" required></label></p>
        <button type="submit">Ajouter</button>
    </form>
    <p><a href="<%= contexte %>/patient/fiche?id=<%= c.getPatientId() %>">Terminer</a></p>
</body>
</html>
