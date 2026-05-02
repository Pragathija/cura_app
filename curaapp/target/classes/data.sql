INSERT INTO medications (name, dosage, form, category, manufacturer, price, stock_quantity, description, prescription_required, side_effects) VALUES
('Paracetamol', '500mg', 'Tablet', 'Analgesic', 'PharmaCorp', 5.0, 1000, 'For mild to moderate pain relief and fever reduction', false, 'Nausea, Rash'),
('Ibuprofen', '200mg', 'Tablet', 'NSAID', 'HealthMakers', 8.5, 800, 'For pain relief and anti-inflammatory', false, 'Stomach upset'),
('Amoxicillin', '250mg', 'Capsule', 'Antibiotic', 'BioCure', 12.0, 500, 'Treats bacterial infections', true, 'Diarrhea, Nausea'),
('Cetirizine', '10mg', 'Tablet', 'Antihistamine', 'AllergyFree', 6.0, 1200, 'Relieves allergy symptoms', false, 'Drowsiness'),
('Aspirin', '75mg', 'Tablet', 'Analgesic', 'HeartCare', 4.5, 1500, 'Low dose for heart protection', false, 'Stomach irritation'),
('Loratadine', '10mg', 'Tablet', 'Antihistamine', 'AllergyFree', 7.0, 900, 'Non-drowsy allergy relief', false, 'Headache'),
('Omeprazole', '20mg', 'Capsule', 'Antacid', 'StomachSoothe', 15.0, 600, 'Treats acid reflux and ulcers', true, 'Headache, Nausea'),
('Metformin', '500mg', 'Tablet', 'Antidiabetic', 'DiaCare', 10.0, 800, 'Manages type 2 diabetes', true, 'Stomach upset'),
('Cough Syrup', '100ml', 'Syrup', 'Cough Suppressant', 'PharmaCorp', 6.5, 400, 'Relieves dry cough', false, 'Drowsiness')
ON CONFLICT DO NOTHING;
