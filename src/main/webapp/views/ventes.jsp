<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Ventes</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/views/sidebar.jsp" %>
    <div class="main-content">

        <div class="topbar">
            <h1>Gestion des Ventes</h1>
            <a href="#" class="btn btn-primary">+ Nouvelle vente</a>
        </div>

        <!-- Stats ventes -->
        <div class="stats-grid">
            <div class="stat-card">
                <span class="stat-label">Ventes aujourd'hui</span>
                <span class="stat-value">34</span>
            </div>
            <div class="stat-card">
                <span class="stat-label">Chiffre du jour</span>
                <span class="stat-value">15 000</span>
                <span class="stat-sub">FCFA</span>
            </div>
            <div class="stat-card">
                <span class="stat-label">Ce mois</span>
                <span class="stat-value">320 000</span>
                <span class="stat-sub">FCFA</span>
            </div>
        </div>

        <table class="table">
            <thead>
                <tr>
                    <th>#</th><th>Médicament</th><th>Quantité</th>
                    <th>Prix unitaire</th><th>Total</th><th>Date</th><th>Statut</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td>001</td><td>Paracétamol</td><td>3</td>
                    <td>500 FCFA</td><td>1 500 FCFA</td>
                    <td>13/05/2026</td>
                    <td><span class="pill green">Payée</span></td>
                </tr>
                <tr>
                    <td>002</td><td>Amoxicilline</td><td>1</td>
                    <td>2500 FCFA</td><td>2 500 FCFA</td>
                    <td>13/05/2026</td>
                    <td><span class="pill orange">En attente</span></td>
                </tr>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>