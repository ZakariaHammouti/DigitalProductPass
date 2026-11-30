import {Link} from "react-router";

function AdminPage() {
    return (
        <>
            <h1>Admin Page</h1>
            <Link to="/admin/applications">Offene Anträge</Link>
        </>
    )
}

export default AdminPage
