<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, mg.itu.model.Consultation, mg.itu.model.LignePrescription, mg.itu.model.Patient" %>
<%!
    static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    Patient p = (Patient) request.getAttribute("patient");
    List<Consultation> consultations = (List<Consultation>) request.getAttribute("consultations");
    boolean medecin = "medecin".equals(session.getAttribute("role_utilisateur"));
%>
<html>
<head><title>Fiche patient</title></head>
<body>
    <h1>Fiche patient</h1>
    <p>
        Connecte : <b><%= esc((String) session.getAttribute("utilisateur_connecte")) %></b>
        - <a href="<%= request.getContextPath() %>/logout">Deconnexion</a>
    </p>

    <table border="1" cellpadding="5">
        <tr><th>ID</th><td><%= p.getId() %></td></tr>
        <tr><th>Nom</th><td><%= esc(p.getNom()) %></td></tr>
        <tr><th>Prenom</th><td><%= esc(p.getPrenom()) %></td></tr>
        <tr><th>Date de naissance</th><td><%= esc(p.getDateNaissance()) %></td></tr>
        <tr><th>Sexe</th><td><%= esc(p.getSexe()) %></td></tr>
        <tr><th>Adresse</th><td><%= esc(p.getAdresse()) %></td></tr>
        <tr><th>Telephone</th><td><%= esc(p.getTelephone()) %></td></tr>
        <tr><th>Email</th><td><%= esc(p.getEmail()) %></td></tr>
    </table>

    <h2>Historique des consultations</h2>
    <% if (medecin) { %>
        <p><a href="<%= request.getContextPath() %>/consultation/form?patientId=<%= p.getId() %>">Nouvelle consultation</a></p>
    <% } %>
    <% if (consultations.isEmpty()) { %>
        <p>Aucune consultation enregistrée.</p>
    <% } else { %>
        <table border="1" cellpadding="5">
            <thead>
                <tr>
                    <th>Date et heure</th><th>Médecin</th><th>Établissement</th>
                    <th>Température (°C)</th><th>Pouls (bpm)</th><th>Tension</th><th>Poids (kg)</th>
                    <th>Médicaments</th>
                </tr>
            </thead>
            <tbody>
                <% for (Consultation c : consultations) { %>
                    <tr>
                        <td><%= esc(c.getDateHeure()) %></td>
                        <td><%= esc(c.getMedecin()) %></td>
                        <td><%= esc(c.getEtablissement()) %></td>
                        <td><%= c.getTemperature() %></td>
                        <td><%= c.getPouls() %></td>
                        <td><%= c.getTensionSystolique() %>/<%= c.getTensionDiastolique() %></td>
                        <td><%= c.getPoids() %></td>
                        <td>
                            <% if (c.getOrdonnance().isEmpty()) { %>
                                Aucun
                            <% } else { %>
                                <ul>
                                    <% for (LignePrescription ligne : c.getOrdonnance()) { %>
                                        <li><%= esc(ligne.getMedicament()) %> · <%= ligne.getPrisesParJour() %>
                                            prise(s) par jour pendant <%= ligne.getDureeJours() %> jour(s)</li>
                                    <% } %>
                                </ul>
                            <% } %>
                            <% if (medecin) { %>
                                <a href="<%= request.getContextPath() %>/consultation/ordonnance?id=<%= c.getId() %>">Ouvrir l’ordonnance</a>
                            <% } %>
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>
    <% } %>

    <!-- Sprint 2 : l'image du QR code sera affichee ici -->
     <%
    String qrCode = (String) request.getAttribute("qrCode");
    if (qrCode != null) {
    %>
        <h3>QR code</h3>
        <img src="data:image/jpeg;base64,<%= qrCode %>" width="200" height="200" alt="QR code du patient"/>
    <%
        } else {
    %>
        <p><i>QR code pas encore genere.</i></p>
    <%
        }
    %>

    <% if (medecin) { %>
        <p>
            <a href="<%= request.getContextPath() %>/patient/form?id=<%= p.getId() %>">Modifier</a>
            - <a href="<%= request.getContextPath() %>/patient/list">Retour a la liste</a>
        </p>
    <% } %>
</body>
</html>