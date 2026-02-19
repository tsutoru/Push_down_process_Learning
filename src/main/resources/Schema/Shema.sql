Create type invoice_status as enum ('DRAFT', 'CONFIRMED', 'PAID');

Create table invoice(
    id serial primary key ,
    customer_name varchar (250) not null ,
    status invoice_status
);

Create table invoice_line(
    id serial primary key,
    invoice_id int not null references invoice(id),
    label varchar (250) not null,
    quantity int not null,
    unit_price numeric(10,2) not null
);

INSERT into invoice (id, customer_name, status) VALUES
                                                (1,'Alice', 'CONFIRMED'),
                                                (2,'bob', 'PAID'),
                                                (3, 'Charlie', 'DRAFT');

INSERT into invoice_line (invoice_id, label, quantity, unit_price) VALUES
                                                                           (1, 'Produit A', 2, 100),
                                                                           (1, 'Produit B', 1, 50),
                                                                           (2, 'Produit A', 5, 100),
                                                                           (2, 'Produit C', 1, 200),
                                                                           (3, 'Produit B', 3, 50);




calculer le montant total de chaque facture

