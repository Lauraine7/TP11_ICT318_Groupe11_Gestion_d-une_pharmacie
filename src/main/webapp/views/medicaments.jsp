<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Médicaments</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/views/sidebar.jsp" %>
    <div class="main-content">

        <div class="topbar">
            <h1>Médicaments</h1>
            <a href="${pageContext.request.contextPath}/medicaments?action=formulaire"
               class="btn btn-primary">+ Ajouter</a>
        </div>

        <!-- Barre de recherche -->
        <div class="search-bar">
            <input type="text" placeholder="Rechercher un médicament..." class="input-search"/>
        </div>

        <table class="table">
            <thead>
                <tr>
                    <th>#</th><th>Nom</th><th>Description</th>
                    <th>Prix</th><th>Quantité</th><th>Catégorie</th>
                    <th>Statut</th><th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <!-- Données fictives (à remplacer par ${medicaments}) -->
                <tr>
                    <td>1</td><td>Paracétamol</td>
                    <td>Analgésique et antipyrétique</td>
                    <td>500 FCFA</td><td>100</td><td>Analgésique</td>
                    <td><span class="pill green">En stock</span></td>
                    <td>
                        <a href="#" class="btn btn-sm">Modifier</a>
                        <a href="#" class="btn btn-sm btn-danger">Supprimer</a>
                    </td>
                </tr>
                <tr>
                    <td>2</td><td>Amoxicilline</td>
                    <td>Antibiotique à large spectre</td>
                    <td>2500 FCFA</td><td>8</td><td>Antibiotique</td>
                    <td><span class="pill orange">Stock faible</span></td>
                    <td>
                        <a href="#" class="btn btn-sm">Modifier</a>
                        <a href="#" class="btn btn-sm btn-danger">Supprimer</a>
                    </td>
                </tr>
                <tr>
                    <td>3</td><td>Ibuprofène</td>
                    <td>Anti-inflammatoire</td>
                    <td>750 FCFA</td><td>0</td><td>Anti-inflammatoire</td>
                    <td><span class="pill red">Rupture</span></td>
                    <td>
                        <a href="#" class="btn btn-sm">Modifier</a>
                        <a href="#" class="btn btn-sm btn-danger">Supprimer</a>
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>