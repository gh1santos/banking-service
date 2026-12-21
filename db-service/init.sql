create table if not exists address(
                                       id serial primary key,
                                       street text not null,
                                       public_place text not null,
                                       number int not null
);

create table if not exists agency(
                                      id serial primary key,
                                      name text not null,
                                      legal_name text not null,
                                      cnpj text not null,
                                      address_id int references endereco
);