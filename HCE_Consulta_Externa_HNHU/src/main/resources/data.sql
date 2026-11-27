-- Carga inicial para una base aislada. Aplicar después de schema.sql y roles.sql.

INSERT INTO usuario (nombre_usuario, nombre_visible, rol_codigo, clave_hash) VALUES
    ('medico', 'Consulta médica', 'MEDICO', '$2b$12$Y20YppWWGggzCGhyUJtu7.CvsXjBgl0s0SBIJkdIoy4RituW7w2f.'),
    ('archivo', 'Archivo clínico', 'ARCHIVO', '$2b$12$2HEhQf0P3MC0ZgDCLHvyMu5NKWEjPOoMXkpvXUbw0bvSnvUWFK8n2'),
    ('administrativo', 'Administración', 'ADMINISTRATIVO', '$2b$12$Lpb0Vblow.w5vCpmvlDTTuUDmzjIp8IPaf2RBIPiGuSy3w6dxUMtG')
ON DUPLICATE KEY UPDATE nombre_usuario = usuario.nombre_usuario;

INSERT INTO paciente (id, dni, nombres, apellidos, fecha_nacimiento) VALUES
    (1, '99073101', 'Mariela Antonia', 'Quispe Huamán', '1981-04-16'),
    (2, '99073102', 'Renato Gabriel', 'Huamán Sulca', '1995-10-27'),
    (3, '99073103', 'Amaya Inés', 'Chávez Tineo', '2018-08-09'),
    (4, '99073104', 'Rocío Milagros', 'Cárdenas Asto', '1989-03-07'),
    (5, '99073105', 'Joaquín Eliseo', 'Apaza Yupanqui', '1973-06-19'),
    (6, '99073106', 'Elena Victoria', 'Becerra Suyón', '1964-12-02'),
    (7, '99073107', 'Nicolás Andrés', 'Cruz Lévano', '1992-02-11'),
    (8, '99073108', 'Killa Teresa', 'Delgado Ccori', '2001-11-03'),
    (9, '99073109', 'Diego Raúl', 'Espinoza Condori', '1984-01-30'),
    (10, '99073110', 'Lucía Beatriz', 'Flores Mayta', '1977-07-21'),
    (11, '99073111', 'Mateo Julián', 'Gamarra Paucara', '2012-09-14'),
    (12, '99073112', 'Yessica Alejandra', 'Núñez Alarcón', '1986-05-24')
ON DUPLICATE KEY UPDATE id = paciente.id;

INSERT INTO historia_clinica (id, numero, paciente_id, servicio, estado) VALUES
    (1, 'HCE-000001', 1, 'Medicina Interna', 'DIGITALIZADO'),
    (2, 'HCE-000002', 2, 'Traumatología', 'PARCIAL'),
    (3, 'HCE-000003', 3, 'Pediatría', 'PENDIENTE_INDEXACION'),
    (4, 'HCE-000004', 4, 'Ginecología', 'DIGITALIZADO'),
    (5, 'HCE-000005', 5, 'Cardiología', 'DIGITALIZADO'),
    (6, 'HCE-000006', 6, 'Oftalmología', 'PARCIAL'),
    (7, 'HCE-000007', 7, 'Dermatología', 'DIGITALIZADO'),
    (8, 'HCE-000008', 8, 'Medicina Física y Rehabilitación', 'DIGITALIZADO'),
    (9, 'HCE-000009', 9, 'Otorrinolaringología', 'PENDIENTE_INDEXACION'),
    (10, 'HCE-000010', 10, 'Neumología', 'DIGITALIZADO'),
    (11, 'HCE-000011', 11, 'Pediatría', 'DIGITALIZADO'),
    (12, 'HCE-000012', 12, 'Endocrinología', 'PARCIAL')
ON DUPLICATE KEY UPDATE id = historia_clinica.id;

INSERT INTO documento_clinico (id, historia_id, titulo, fecha, estado, contenido) VALUES
    (1, 1, 'Nota de consulta externa', '2026-11-04', 'DISPONIBLE', 'Acude a control por fatiga al final de la jornada. Sin disnea en reposo. Examen: frecuencia cardíaca regular, hidratación conservada. Se revisaron los resultados entregados y se programó control en consulta externa.'),
    (2, 1, 'Informe de laboratorio', '2026-11-05', 'DISPONIBLE', 'Hemoglobina 12,8 g/dL. Glucosa en ayunas 93 mg/dL. Muestras procesadas en condiciones adecuadas. Informe incorporado a la historia clínica para revisión por el servicio.'),
    (3, 2, 'Evaluación traumatológica', '2026-11-05', 'DISPONIBLE', 'Dolor en tobillo derecho tras inversión durante actividad deportiva. Edema lateral leve, pulsos distales presentes. Revisión programada tras el informe de imágenes.'),
    (4, 2, 'Informe radiológico', '2026-11-06', 'PENDIENTE_INDEXACION', NULL),
    (5, 3, 'Control de crecimiento y desarrollo', '2026-11-06', 'PENDIENTE_INDEXACION', NULL),
    (6, 3, 'Interconsulta pediátrica', '2026-11-07', 'PENDIENTE_INDEXACION', NULL),
    (7, 4, 'Control ginecológico', '2026-11-07', 'DISPONIBLE', 'Consulta de seguimiento. Niega dolor pélvico y sangrado intermenstrual. Se registran antecedentes y la fecha del próximo control.'),
    (8, 4, 'Informe ecográfico', '2026-11-08', 'DISPONIBLE', 'Estudio transvaginal revisado en consulta. Útero en anteversión. Ovarios identificados sin hallazgos focales en este control.'),
    (9, 5, 'Consulta de cardiología', '2026-11-08', 'DISPONIBLE', 'Control ambulatorio. Niega dolor torácico reciente. Pulso regular a la auscultación. Se comparó el registro actual con el anterior y se dejó constancia del seguimiento.'),
    (10, 5, 'Electrocardiograma', '2026-11-09', 'DISPONIBLE', 'Ritmo sinusal. Frecuencia de 69 latidos por minuto. Conducción auriculoventricular conservada en este registro.'),
    (11, 6, 'Evaluación oftalmológica', '2026-11-09', 'DISPONIBLE', 'Refiere dificultad para lectura de cerca. Agudeza visual de lejos conservada con corrección habitual. Se registró refracción para el siguiente control.'),
    (12, 6, 'Resultado de refracción', '2026-11-10', 'PENDIENTE_INDEXACION', NULL),
    (13, 7, 'Nota de dermatología', '2026-11-10', 'DISPONIBLE', 'Refiere prurito intermitente en antebrazos. Piel seca con excoriaciones superficiales, sin exudado. Se registraron desencadenantes referidos y fecha de reevaluación.'),
    (14, 7, 'Evolución ambulatoria', '2026-11-11', 'DISPONIBLE', 'Menor prurito desde la consulta previa. Sin nuevas lesiones en la exploración. Nota de evolución incorporada al expediente.'),
    (15, 8, 'Valoración funcional', '2026-11-11', 'DISPONIBLE', 'Molestia lumbar al permanecer sentada. Marcha independiente. Se documentan tolerancia a la movilidad y objetivos funcionales para el control.'),
    (16, 8, 'Evolución de rehabilitación', '2026-11-12', 'DISPONIBLE', 'Refiere mayor tolerancia a la marcha. Se actualiza la evaluación funcional y se registra la siguiente cita.'),
    (17, 9, 'Consulta de otorrinolaringología', '2026-11-12', 'PENDIENTE_INDEXACION', NULL),
    (18, 9, 'Evaluación audiométrica', '2026-11-13', 'PENDIENTE_INDEXACION', NULL),
    (19, 10, 'Control de neumología', '2026-11-13', 'DISPONIBLE', 'Acude a seguimiento por tos de esfuerzo. Saturación de oxígeno 97 % en aire ambiente. Auscultación sin ruidos agregados en este control.'),
    (20, 10, 'Informe funcional respiratorio', '2026-11-14', 'DISPONIBLE', 'Maniobras reproducibles según anotación del técnico. Informe revisado en consulta y agregado al expediente.'),
    (21, 11, 'Control ambulatorio', '2026-11-14', 'DISPONIBLE', 'Asiste con familiar responsable. Apetito conservado. Se consignan talla y peso en la ficha de crecimiento. Se programó seguimiento anual.'),
    (22, 11, 'Hoja de evolución', '2026-11-15', 'DISPONIBLE', 'Sin síntomas intercurrentes desde el control previo. Se revisó la información del seguimiento con el familiar responsable.'),
    (23, 12, 'Consulta de endocrinología', '2026-11-15', 'DISPONIBLE', 'Acude a revisión de controles ambulatorios. Sin cambios recientes referidos en peso o apetito. Se solicitó incorporar resultados externos al expediente.'),
    (24, 12, 'Perfil tiroideo', '2026-11-16', 'PENDIENTE_INDEXACION', NULL)
ON DUPLICATE KEY UPDATE id = documento_clinico.id;

INSERT INTO guia (id, titulo, categoria, version, fecha_vigencia, archivo_pdf)
VALUES (1, 'Registro en consulta externa', 'CLINICA', '1.0', '2026-11-02', X'255044462d312e340a25e2e3cfd30a312030206f626a0a3c3c202f54797065202f436174616c6f67202f5061676573203220302052203e3e0a656e646f626a0a322030206f626a0a3c3c202f54797065202f5061676573202f4b696473205b33203020525d202f436f756e742031203e3e0a656e646f626a0a332030206f626a0a3c3c202f54797065202f50616765202f506172656e74203220302052202f4d65646961426f78205b30203020353935203834325d202f5265736f7572636573203c3c202f466f6e74203c3c202f4631203420302052203e3e203e3e202f436f6e74656e7473203520302052203e3e0a656e646f626a0a342030206f626a0a3c3c202f54797065202f466f6e74202f53756274797065202f5479706531202f42617365466f6e74202f48656c766574696361202f456e636f64696e67202f57696e416e7369456e636f64696e67203e3e0a656e646f626a0a352030206f626a0a3c3c202f4c656e67746820353133203e3e0a73747265616d0a302e303320302e323020302e3236207267204254202f4631203131205466203532203738302054642028484f53504954414c204e4143494f4e414c20484950d34c49544f20554e414e55452920546a2045540a4254202f4631203139205466203532203733302054642028526567697374726f20656e20636f6e73756c74612065787465726e612920546a2045540a4254202f463120313220546620313720544c203532203638362054640a28566572696669636172206c61206964656e7469646164206465206c6120706572736f6e6120616e7465732064652076696e63756c6172206c61206174656e6369f36e206120756e612920546a20542a0a28686973746f72696120636ced6e6963612e2920546a20542a0a542a0a2852656769737472617220656c206d6f7469766f20646520636f6e73756c74612c206c6f7320616e7465636564656e7465732070657274696e656e7465732079206c6f732920546a20542a0a2868616c6c617a676f73206465206c61206576616c75616369f36e2e2920546a20542a0a542a0a2852657669736172206c61206665636861206465206174656e6369f36e2079206c61206964656e7469666963616369f36e2064656c2070726f666573696f6e616c20616e7465732064652920546a20542a0a2863657272617220656c20726567697374726f2e2920546a20542a0a542a0a45540a656e6473747265616d0a656e646f626a0a787265660a3020360a303030303030303030302036353533352066200a30303030303030303135203030303030206e200a30303030303030303634203030303030206e200a30303030303030313231203030303030206e200a30303030303030323437203030303030206e200a30303030303030333434203030303030206e200a747261696c65720a3c3c202f53697a652036202f526f6f74203120302052203e3e0a7374617274787265660a3930370a2525454f460a')
ON DUPLICATE KEY UPDATE id = guia.id;

INSERT INTO guia (id, titulo, categoria, version, fecha_vigencia, archivo_pdf)
VALUES (2, 'Control de calidad de digitalización', 'DIGITALIZACION', '1.0', '2026-11-04', X'255044462d312e340a25e2e3cfd30a312030206f626a0a3c3c202f54797065202f436174616c6f67202f5061676573203220302052203e3e0a656e646f626a0a322030206f626a0a3c3c202f54797065202f5061676573202f4b696473205b33203020525d202f436f756e742031203e3e0a656e646f626a0a332030206f626a0a3c3c202f54797065202f50616765202f506172656e74203220302052202f4d65646961426f78205b30203020353935203834325d202f5265736f7572636573203c3c202f466f6e74203c3c202f4631203420302052203e3e203e3e202f436f6e74656e7473203520302052203e3e0a656e646f626a0a342030206f626a0a3c3c202f54797065202f466f6e74202f53756274797065202f5479706531202f42617365466f6e74202f48656c766574696361202f456e636f64696e67202f57696e416e7369456e636f64696e67203e3e0a656e646f626a0a352030206f626a0a3c3c202f4c656e67746820343639203e3e0a73747265616d0a302e303320302e323020302e3236207267204254202f4631203131205466203532203738302054642028484f53504954414c204e4143494f4e414c20484950d34c49544f20554e414e55452920546a2045540a4254202f4631203139205466203532203733302054642028436f6e74726f6c2064652063616c69646164206465206469676974616c697a616369f36e2920546a2045540a4254202f463120313220546620313720544c203532203638362054640a28436f6d70726f62617220717565206c6120686973746f726961207920656c20646f63756d656e746f20636f72726573706f6e64616e20616e7465732064652072656769737472617220656c2920546a20542a0a28ed6e646963652e2920546a20542a0a542a0a2852657669736172206c65676962696c696461642c206f7269656e74616369f36e2c206f7264656e207920636f6d706c65746974756420646520746f646173206c61732070e167696e61732e2920546a20542a0a542a0a284d616e74656e657220656c20646f63756d656e746f2070656e6469656e746520646520696e646578616369f36e206861737461207175652066696e616c69636520656c2920546a20542a0a28636f6e74726f6c2e2920546a20542a0a542a0a45540a656e6473747265616d0a656e646f626a0a787265660a3020360a303030303030303030302036353533352066200a30303030303030303135203030303030206e200a30303030303030303634203030303030206e200a30303030303030313231203030303030206e200a30303030303030323437203030303030206e200a30303030303030333434203030303030206e200a747261696c65720a3c3c202f53697a652036202f526f6f74203120302052203e3e0a7374617274787265660a3836330a2525454f460a')
ON DUPLICATE KEY UPDATE id = guia.id;
