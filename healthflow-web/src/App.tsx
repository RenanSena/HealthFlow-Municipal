import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './App.css'
import { MunicipalityProvider } from './context/MunicipalityContext'
import { AuthProvider } from './auth/AuthProvider'
import { DashboardPage } from './pages/DashboardPage'
import { CaseDetailsPage } from './pages/CaseDetailsPage'
import { AppLayout } from './components/AppLayout'

function App() {
  return (
    <BrowserRouter>
      <MunicipalityProvider>
        <AuthProvider>
          <AppLayout>
            <Routes>
              <Route path="/" element={<DashboardPage />} />
              <Route path="/requests/:id" element={<CaseDetailsPage />} />
            </Routes>
          </AppLayout>
        </AuthProvider>
      </MunicipalityProvider>
    </BrowserRouter>
  )
}

export default App
