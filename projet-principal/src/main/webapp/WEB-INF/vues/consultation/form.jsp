<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, mg.itu.model.Consultation, mg.itu.model.Etablissement, mg.itu.model.Patient" %>
<%!
    static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    Consultation consultation = (Consultation) request.getAttribute("consultation");
    List<Etablissement> etablissements = (List<Etablissement>) request.getAttribute("etablissements");
    String erreur = (String) request.getAttribute("erreur");
    String contexte = request.getContextPath();
%>
<!doctype html>
<html lang="fr">
<head><title>Nouvelle consultation</title></head>
<body>
    <h1>Nouvelle consultation</h1>
    <p>Patient : <%= esc(patient.getPrenom()) %> <%= esc(patient.getNom()) %></p>
    <% if (erreur != null) { %><p role="alert"><%= esc(erreur) %></p><% } %>
    <form method="post" action="<%= contexte %>/consultation/save">
        <input type="hidden" name="patientId" value="<%= patient.getId() %>">
        <p><label>Date et heure
            <input type="datetime-local" name="dateHeure" value="<%= esc(consultation.getDateHeure()) %>">
        </label></p>
        <p><label>Établissement
            <select name="etablissementId" required>
                <option value="">Choisir un établissement</option>
                <% for (Etablissement e : etablissements) { %>
                    <option value="<%= e.getId() %>" <%= e.getId() == consultation.getEtablissementId() ? "selected" : "" %>>
                        <%= esc(e.getNom()) %>
                    </option>
                <% } %>
            </select>
        </label></p>
        <p><label>Température (°C)
            <input type="number" name="temperature" min="0.1" max="9999.9" step="0.1" required
                   value="<%= consultation.getTemperature() > 0 ? Double.toString(consultation.getTemperature()) : "" %>">
        </label></p>
        <p><label>Pouls (bpm)
            <input type="number" name="pouls" min="1" required
                   value="<%= consultation.getPouls() > 0 ? Integer.toString(consultation.getPouls()) : "" %>">
        </label></p>
        <p><label>Tension systolique
            <input type="number" name="tensionSystolique" min="1" required
                   value="<%= consultation.getTensionSystolique() > 0 ? Integer.toString(consultation.getTensionSystolique()) : "" %>">
        </label></p>
        <p><label>Tension diastolique
            <input type="number" name="tensionDiastolique" min="1" required
                   value="<%= consultation.getTensionDiastolique() > 0 ? Integer.toString(consultation.getTensionDiastolique()) : "" %>">
        </label></p>
        <p><label>Poids (kg)
            <input type="number" name="poids" min="0.1" max="9999.9" step="0.1" required
                   value="<%= consultation.getPoids() > 0 ? Double.toString(consultation.getPoids()) : "" %>">
        </label></p>
        <button type="submit">Enregistrer la consultation</button>
        <a href="<%= contexte %>/patient/fiche?id=<%= patient.getId() %>">Annuler</a>
    </form>
</body>
</html>
