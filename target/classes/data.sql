INSERT INTO tags (name, description) VALUES
                                         ('silencioso', 'Ambiente com baixo ruido'),
                                         ('luz-baixa', 'Iluminacao suave ou reduzida'),
                                         ('estudo', 'Bom para concentracao'),
                                         ('pausa', 'Adequado para descanso curto')
    ON CONFLICT (name) DO NOTHING;
