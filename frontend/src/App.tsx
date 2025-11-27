/**
 * Aplicación Principal - Emergency Management System
 * 
 * Este es el componente raíz de la aplicación React.
 * Configura el tema de Material-UI y el enrutamiento principal.
 * 
 * @author Emergency System Team
 * @version 1.0.0
 */

import { ThemeProvider, createTheme, CssBaseline, Container, Typography, Box } from '@mui/material';
import { LocalHospital } from '@mui/icons-material';

// Tema personalizado del sistema
const theme = createTheme({
    palette: {
        mode: 'light',
        primary: {
            main: '#1976d2', // Azul médico
        },
        secondary: {
            main: '#dc004e', // Rojo emergencia
        },
        error: {
            main: '#f44336',
        },
        warning: {
            main: '#ff9800',
        },
        success: {
            main: '#4caf50',
        },
    },
    typography: {
        fontFamily: '"Roboto", "Helvetica", "Arial", sans-serif',
        h1: {
            fontSize: '2.5rem',
            fontWeight: 600,
        },
    },
});

function App() {
    return (
        <ThemeProvider theme={theme}>
            <CssBaseline />
            <Container maxWidth="lg">
                <Box
                    sx={{
                        minHeight: '100vh',
                        display: 'flex',
                        flexDirection: 'column',
                        justifyContent: 'center',
                        alignItems: 'center',
                        textAlign: 'center',
                    }}
                >
                    <LocalHospital sx={{ fontSize: 100, color: 'primary.main', mb: 3 }} />
                    <Typography variant="h1" component="h1" gutterBottom>
                        Emergency Management System
                    </Typography>
                    <Typography variant="h5" color="text.secondary" paragraph>
                        Sistema de Gestión de Emergencias Médicas
                    </Typography>
                    <Typography variant="body1" color="text.secondary" sx={{ mt: 2 }}>
                        ✅ Backend: <a href="http://localhost:8080/actuator/health" target="_blank" rel="noopener noreferrer">
                            http://localhost:8080
                        </a>
                    </Typography>
                    <Typography variant="body1" color="text.secondary">
                        ✅ Frontend: http://localhost:3000
                    </Typography>
                    <Typography variant="body1" color="text.secondary">
                        📚 API Docs: <a href="http://localhost:8080/swagger-ui.html" target="_blank" rel="noopener noreferrer">
                            Swagger UI
                        </a>
                    </Typography>
                    <Typography variant="body1" color="text.secondary">
                        🗄️ Database: <a href="http://localhost:8081" target="_blank" rel="noopener noreferrer">
                            Adminer
                        </a>
                    </Typography>
                    <Box sx={{ mt: 4, p: 3, bgcolor: 'success.light', borderRadius: 2 }}>
                        <Typography variant="h6" color="success.dark">
                            🎉 Sistema Inicializado Correctamente
                        </Typography>
                        <Typography variant="body2" color="success.dark" sx={{ mt: 1 }}>
                            Todos los servicios están corriendo. Listo para desarrollo.
                        </Typography>
                    </Box>
                </Box>
            </Container>
        </ThemeProvider>
    );
}

export default App;
