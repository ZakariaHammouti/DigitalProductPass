import {Link} from "react-router";

function AdminPage() {
    return (
        <>
            <h1>Admin-Bereich</h1>
            <Link to="/admin/applications">Offene Anträge</Link>
            <Link to="/admin/authorities">Behörden</Link>
            <Link to="/admin/users">Benutzer</Link>
        </>
    )
}

export default AdminPage
