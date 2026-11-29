import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import RotaPrivada from './components/RotaPrivada'
import Layout from './components/Layout'
import Login from './pages/Login'
import Inicio from './pages/Inicio'
import Curriculo from './pages/Curriculo'
import Cursos from './pages/Cursos'
import Disciplinas from './pages/Disciplinas'
import Professores from './pages/Professores'
import Alunos from './pages/Alunos'
import Matricula from './pages/Matricula'

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<Login />} />

          <Route
            element={
              <RotaPrivada>
                <Layout />
              </RotaPrivada>
            }
          >
            <Route path="/" element={<Inicio />} />
            <Route
              path="/curriculo"
              element={
                <RotaPrivada perfil="SECRETARIA">
                  <Curriculo />
                </RotaPrivada>
              }
            />
            <Route
              path="/cursos"
              element={
                <RotaPrivada perfil="SECRETARIA">
                  <Cursos />
                </RotaPrivada>
              }
            />
            <Route
              path="/disciplinas"
              element={
                <RotaPrivada perfil="SECRETARIA">
                  <Disciplinas />
                </RotaPrivada>
              }
            />
            <Route
              path="/professores"
              element={
                <RotaPrivada perfil="SECRETARIA">
                  <Professores />
                </RotaPrivada>
              }
            />
            <Route
              path="/alunos"
              element={
                <RotaPrivada perfil="SECRETARIA">
                  <Alunos />
                </RotaPrivada>
              }
            />
            <Route
              path="/matricula"
              element={
                <RotaPrivada perfil="ALUNO">
                  <Matricula />
                </RotaPrivada>
              }
            />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App
