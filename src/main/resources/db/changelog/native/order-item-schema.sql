create table order_items(
    id bigserial primary key,
    order_id uuid not null references orders(id),
    product_name varchar(1000) not null,
    quantity integer not null check ( quantity > 0 ),
    price decimal(10, 2) not null check ( price > 0 )
);