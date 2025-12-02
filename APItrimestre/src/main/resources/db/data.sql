USE `ProjectsDB`;

-- -----------------------------------------------------
-- Insertar estados (status)
-- -----------------------------------------------------
INSERT INTO `status` (`status_name`) VALUES
('En desarrollo'),
('Finalizado'),
('Pendiente de revisión'),
('Cancelado');

-- -----------------------------------------------------
-- Insertar tecnologías
-- -----------------------------------------------------
INSERT INTO `technologies` (`tech_name`) VALUES
('Java'),
('Spring Boot'),
('MySQL'),
('React'),
('Angular'),
('Python'),
('Docker');

-- -----------------------------------------------------
-- Insertar desarrolladores
-- -----------------------------------------------------
INSERT INTO `developers` (`dev_name`, `dev_surname`, `email`, `linkedin_url`, `github_url`) VALUES
('Carlos', 'Pérez', 'carlos.perez@example.com', 'https://linkedin.com/in/carlosperez', 'https://github.com/carlosperez'),
('Lucía', 'Gómez', 'lucia.gomez@example.com', 'https://linkedin.com/in/luciagomez', 'https://github.com/luciagomez'),
('David', 'Ruiz', 'david.ruiz@example.com', 'https://linkedin.com/in/davidruiz', 'https://github.com/davidruiz'),
('Elena', 'Martínez', 'elena.martinez@example.com', 'https://linkedin.com/in/elenamartinez', 'https://github.com/elenamartinez');

-- -----------------------------------------------------
-- Insertar proyectos
-- -----------------------------------------------------
INSERT INTO `projects`
(`project_name`, `description`, `start_date`, `end_date`, `repository_url`, `demo_url`, `picture`, `status_status_id`) VALUES
('Gestor de Tareas', 
 'Aplicación web que permite a los usuarios crear, asignar y controlar el progreso de tareas en equipos de trabajo. Incluye autenticación JWT y panel administrativo.', 
 '2024-01-15', '2024-04-10', 
 'https://github.com/carlosperez/task-manager', 
 'https://demo-taskmanager.example.com', 
 'https://picsum.photos/400/200?random=1', 
 2),

('Ecommerce API', 
 'API RESTful construida con Spring Boot y MySQL para gestionar productos, usuarios y pedidos. Utiliza controladores versionados y buenas prácticas REST.', 
 '2023-09-10', '2023-12-20', 
 'https://github.com/luciagomez/ecommerce-api', 
 NULL, 
 'https://picsum.photos/400/200?random=2', 
 2),

('Portfolio Personal', 
 'Sitio web de presentación personal con React y Spring Boot, donde se muestran proyectos, tecnologías dominadas y enlaces a redes profesionales.', 
 '2024-03-01', NULL, 
 'https://github.com/davidruiz/portfolio', 
 'https://portfolio.davidruiz.dev', 
 'https://picsum.photos/400/200?random=3', 
 1),

('App de Gestión Escolar', 
 'Sistema integral para administración de colegios: notas, asistencia, matrículas y reportes. Backend en Spring Boot y frontend Angular.', 
 '2024-05-20', NULL, 
 'https://github.com/elenamartinez/school-app', 
 NULL, 
 'https://picsum.photos/400/200?random=4', 
 1);

-- -----------------------------------------------------
-- Relación N:M entre developers y projects
-- -----------------------------------------------------
INSERT INTO `developers_worked_on_projects` (`developers_dev_id`, `projects_project_id`) VALUES
(1, 1), -- Carlos -> Gestor de Tareas
(2, 2), -- Lucía -> Ecommerce API
(3, 3), -- David -> Portfolio
(4, 4), -- Elena -> App Escolar
(1, 2), -- Carlos también colaboró en Ecommerce API
(2, 4), -- Lucía también en App Escolar
(3, 1); -- David también en Gestor de Tareas

-- -----------------------------------------------------
-- Relación N:M entre technologies y projects
-- -----------------------------------------------------
INSERT INTO `technologies_used_in_projects` (`technologies_tech_id`, `projects_project_id`) VALUES
(1, 1), -- Java
(2, 1), -- Spring Boot
(3, 1), -- MySQL
(1, 2),
(2, 2),
(3, 2),
(7, 2), -- Docker
(2, 3),
(3, 3),
(4, 3), -- React
(1, 4),
(2, 4),
(3, 4),
(5, 4); -- Angular
